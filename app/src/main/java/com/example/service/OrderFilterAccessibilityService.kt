package com.example.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.CaptainFilterApp
import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionMode
import com.example.data.model.FilterConfig
import com.example.domain.OrderDecisionEngine
import com.example.domain.OrderParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

class OrderFilterAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var lastOfferFingerprint: String = ""

    @Volatile
    private var lastActionTimeMs: Long = 0L

    @Volatile
    private var isProcessing: Boolean = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        ServiceStateHolder.setConnected(true)
        ServiceStateHolder.updateLastActivity("الخدمة متصلة وجاهزة لقراءة الطلبات")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || isProcessing) return
        val pkgName = event.packageName?.toString()?.lowercase(Locale.ROOT) ?: return
        if (pkgName == packageName.lowercase(Locale.ROOT)) return

        val now = System.currentTimeMillis()
        if (now - lastActionTimeMs < 1500L) return

        val root = rootInActiveWindow ?: return
        val texts = mutableListOf<String>()
        collectTexts(root, texts, 0)
        if (texts.isEmpty()) return
        val joinedText = texts.joinToString(" | ")

        serviceScope.launch {
            if (isProcessing) return@launch
            isProcessing = true
            try {
                val app = application as? CaptainFilterApp ?: return@launch
                val config = app.repository.configFlow.first()
                if (!config.isMasterEnabled) return@launch

                val enabledApps = app.repository.getEnabledAppsSnapshot()
                val matchedApp = enabledApps.firstOrNull { candidate ->
                    candidate.allPackageMatchers().any { matcher ->
                        pkgName == matcher || pkgName.contains(matcher)
                    }
                } ?: return@launch

                val parsed = OrderParser.parse(
                    rawText = joinedText,
                    acceptKeywords = matchedApp.acceptKeywordList(),
                    declineKeywords = matchedApp.declineKeywordList()
                )

                // Only act on screens that actually look like an incoming ride/delivery offer
                val looksLikeOffer = parsed.detectedAcceptKeyword != null &&
                    (parsed.priceJod != null || parsed.pickupMinutes != null)
                if (!looksLikeOffer) return@launch

                val fingerprint = "${matchedApp.id}:${parsed.priceJod}:${parsed.pickupMinutes}:${parsed.distanceKm}"
                if (fingerprint == lastOfferFingerprint &&
                    System.currentTimeMillis() - lastActionTimeMs < 12_000L
                ) {
                    return@launch
                }

                val result = OrderDecisionEngine.evaluate(parsed, config, matchedApp)
                lastOfferFingerprint = fingerprint
                lastActionTimeMs = System.currentTimeMillis()

                ServiceStateHolder.updateLastActivity(
                    "${matchedApp.displayName}: ${result.decision.labelAr}"
                )

                if (config.actionDelayMs > 0) {
                    delay(config.actionDelayMs.toLong())
                }

                performActionIfConfigured(config, matchedApp, result.matchesRules)

                app.repository.recordDecision(
                    app = matchedApp,
                    parsed = parsed,
                    result = result,
                    isSimulated = false
                )

                if (config.vibrateOnDecision) {
                    FeedbackNotifier.vibrate(this@OrderFilterAccessibilityService, result.matchesRules)
                }
                if (config.notifyOnDecision) {
                    FeedbackNotifier.notifyDecision(
                        context = this@OrderFilterAccessibilityService,
                        title = "${matchedApp.displayName} — ${result.decision.labelAr}",
                        body = result.reasonAr
                    )
                }
            } finally {
                isProcessing = false
            }
        }
    }

    private fun performActionIfConfigured(
        config: FilterConfig,
        matchedApp: SupportedAppEntity,
        matchesRules: Boolean
    ) {
        val currentRoot = rootInActiveWindow ?: return
        when (config.mode) {
            DecisionMode.AUTO_BOTH -> {
                val keywords = if (matchesRules) {
                    matchedApp.acceptKeywordList()
                } else {
                    matchedApp.declineKeywordList()
                }
                findAndClickButton(currentRoot, keywords)
            }
            DecisionMode.ACCEPT_ONLY -> {
                if (matchesRules) {
                    findAndClickButton(currentRoot, matchedApp.acceptKeywordList())
                }
            }
            DecisionMode.NOTIFY_ONLY -> Unit
        }
    }

    private fun collectTexts(node: AccessibilityNodeInfo?, out: MutableList<String>, depth: Int) {
        if (node == null || depth > 25 || out.size > 120) return
        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        node.contentDescription?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        for (i in 0 until node.childCount) {
            collectTexts(node.getChild(i), out, depth + 1)
        }
    }

    private fun findAndClickButton(root: AccessibilityNodeInfo, keywords: List<String>): Boolean {
        val normalizedKeywords = keywords.map { it.lowercase(Locale.ROOT) }
        val candidate = findMatchingNode(root, normalizedKeywords, 0) ?: return false
        var clickable: AccessibilityNodeInfo? = candidate
        var hops = 0
        while (clickable != null && !clickable.isClickable && hops < 4) {
            clickable = clickable.parent
            hops++
        }
        return (clickable ?: candidate).performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findMatchingNode(
        node: AccessibilityNodeInfo?,
        normalizedKeywords: List<String>,
        depth: Int
    ): AccessibilityNodeInfo? {
        if (node == null || depth > 25) return null
        val text = node.text?.toString()?.trim()?.lowercase(Locale.ROOT) ?: ""
        val desc = node.contentDescription?.toString()?.trim()?.lowercase(Locale.ROOT) ?: ""
        val matches = normalizedKeywords.any { kw ->
            kw.isNotEmpty() && (text == kw || desc == kw || text.contains(kw) || desc.contains(kw))
        }
        if (matches && node.isVisibleToUser) {
            return node
        }
        for (i in 0 until node.childCount) {
            val found = findMatchingNode(node.getChild(i), normalizedKeywords, depth + 1)
            if (found != null) return found
        }
        return null
    }

    override fun onInterrupt() {
        ServiceStateHolder.setConnected(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        ServiceStateHolder.setConnected(false)
        serviceScope.cancel()
    }
}
