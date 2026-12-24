package com.example.domain

import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionMode
import com.example.data.model.DecisionResult
import com.example.data.model.DecisionType
import com.example.data.model.FilterConfig
import com.example.data.model.ParsedOrder
import java.util.Locale

object OrderDecisionEngine {

    fun evaluate(
        order: ParsedOrder,
        config: FilterConfig,
        app: SupportedAppEntity? = null
    ): DecisionResult {
        val minPrice = app?.customMinPriceJod ?: config.minPriceJod
        val maxMinutes = app?.customMaxMinutes ?: config.maxPickupMinutes

        val price = order.priceJod
        val eta = order.pickupMinutes
        val jodPerMin = if (price != null && eta != null && eta > 0) {
            price / eta.toDouble()
        } else {
            null
        }

        val rejectionReasons = mutableListOf<String>()

        if (price == null) {
            rejectionReasons.add("تعذر قراءة سعر الطلب على الشاشة")
        } else {
            if (price < minPrice) {
                rejectionReasons.add(
                    "السعر (${OrderParser.formatJod(price)} د.أ) أقل من الحد الأدنى (${OrderParser.formatJod(minPrice)} د.أ)"
                )
            }
            if (config.useMaxPrice && price > config.maxPriceJod) {
                rejectionReasons.add(
                    "السعر (${OrderParser.formatJod(price)} د.أ) أعلى من السقف المحدد (${OrderParser.formatJod(config.maxPriceJod)} د.أ)"
                )
            }
        }

        if (eta == null) {
            rejectionReasons.add("تعذر قراءة مدة الوصول للعميل")
        } else if (eta > maxMinutes) {
            rejectionReasons.add(
                "مدة الوصول ($eta د) أطول من الحد الأقصى ($maxMinutes د)"
            )
        }

        if (config.useMinJodPerMinute && jodPerMin != null && rejectionReasons.isEmpty()) {
            if (jodPerMin < config.minJodPerMinute) {
                val actualFormatted = String.format(Locale.US, "%.2f", jodPerMin)
                val targetFormatted = String.format(Locale.US, "%.2f", config.minJodPerMinute)
                rejectionReasons.add(
                    "العائد ($actualFormatted د.أ/د) أقل من الحد ($targetFormatted د.أ/د)"
                )
            }
        }

        val matches = rejectionReasons.isEmpty()

        val decisionType = when (config.mode) {
            DecisionMode.AUTO_BOTH -> if (matches) DecisionType.ACCEPTED else DecisionType.DECLINED
            DecisionMode.ACCEPT_ONLY -> if (matches) DecisionType.ACCEPTED else DecisionType.NOTIFY_DECLINE
            DecisionMode.NOTIFY_ONLY -> if (matches) DecisionType.NOTIFY_ACCEPT else DecisionType.NOTIFY_DECLINE
        }

        val reasonText = if (matches) {
            val priceStr = price?.let { "${OrderParser.formatJod(it)} د.أ" } ?: "—"
            val etaStr = eta?.let { "$it د" } ?: "—"
            val rateSuffix = jodPerMin?.let {
                " • ${String.format(Locale.US, "%.2f", it)} د.أ/د"
            } ?: ""
            "مطابق للشروط: السعر $priceStr والوصول $etaStr$rateSuffix"
        } else {
            rejectionReasons.joinToString(" • ")
        }

        return DecisionResult(
            decision = decisionType,
            matchesRules = matches,
            reasonAr = reasonText,
            effectiveMinPrice = minPrice,
            effectiveMaxMinutes = maxMinutes,
            jodPerMinute = jodPerMin
        )
    }

    fun buildRuleSummaryAr(config: FilterConfig): String {
        val pricePart = if (config.useMaxPrice) {
            "بين ${OrderParser.formatJod(config.minPriceJod)} و ${OrderParser.formatJod(config.maxPriceJod)} د.أ"
        } else {
            "${OrderParser.formatJod(config.minPriceJod)} د.أ أو أكثر"
        }
        val etaPart = "${config.maxPickupMinutes} دقائق أو أقل"
        val ratePart = if (config.useMinJodPerMinute) {
            " بعائد لا يقل عن ${OrderParser.formatJod(config.minJodPerMinute)} د.أ لكل دقيقة"
        } else {
            ""
        }
        val actionWord = when (config.mode) {
            DecisionMode.AUTO_BOTH -> "سيتم القبول تلقائياً (ورفض الباقي)"
            DecisionMode.ACCEPT_ONLY -> "سيتم القبول تلقائياً (وترك الباقي دون رفض)"
            DecisionMode.NOTIFY_ONLY -> "سيتم إرسال إشعار تنبيهي دون نقر"
        }
        return "$actionWord إذا كان سعر الطلب $pricePart ومدة الوصول إلى العميل $etaPart$ratePart."
    }
}
