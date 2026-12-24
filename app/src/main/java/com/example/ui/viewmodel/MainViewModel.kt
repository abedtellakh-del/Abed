package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.CaptainFilterApp
import com.example.data.local.OrderDecisionEntity
import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionMode
import com.example.data.model.DecisionResult
import com.example.data.model.DecisionType
import com.example.data.model.FilterConfig
import com.example.data.model.ParsedOrder
import com.example.data.model.ThemePreference
import com.example.service.FeedbackNotifier
import com.example.service.ServiceStateHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME, RULES, APPS, HISTORY
}

enum class HistoryFilter(val labelAr: String) {
    ALL("الكل"),
    ACCEPTED("مقبولة"),
    DECLINED("مرفوضة"),
    SIMULATED("تجريبية")
}

data class CockpitStats(
    val acceptedCount: Int = 0,
    val declinedCount: Int = 0,
    val totalAcceptedValueJod: Double = 0.0,
    val avgAcceptedFareJod: Double = 0.0,
    val acceptanceRatePercent: Int = 0
)

data class MainUiState(
    val config: FilterConfig = FilterConfig(),
    val apps: List<SupportedAppEntity> = emptyList(),
    val decisions: List<OrderDecisionEntity> = emptyList(),
    val isServiceConnected: Boolean = false,
    val isServiceEnabledInSettings: Boolean = false,
    val lastActivityText: String? = null,
    val stats: CockpitStats = CockpitStats()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as CaptainFilterApp).repository
    private val settingsEnabledFlow = MutableStateFlow(
        ServiceStateHolder.isServiceEnabledInSettings(application)
    )

    val uiState: StateFlow<MainUiState> = combine(
        repo.configFlow,
        repo.appsFlow,
        repo.decisionsFlow,
        ServiceStateHolder.isConnected,
        settingsEnabledFlow,
        ServiceStateHolder.lastActivityText
    ) { values ->
        val config = values[0] as FilterConfig
        @Suppress("UNCHECKED_CAST")
        val apps = values[1] as List<SupportedAppEntity>
        @Suppress("UNCHECKED_CAST")
        val decisions = values[2] as List<OrderDecisionEntity>
        val connected = values[3] as Boolean
        val enabledInSettings = values[4] as Boolean
        val lastActivity = values[5] as String?

        MainUiState(
            config = config,
            apps = apps,
            decisions = decisions,
            isServiceConnected = connected,
            isServiceEnabledInSettings = enabledInSettings,
            lastActivityText = lastActivity,
            stats = computeStats(decisions)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun refreshServiceStatus() {
        settingsEnabledFlow.value = ServiceStateHolder.isServiceEnabledInSettings(getApplication())
    }

    private fun computeStats(decisions: List<OrderDecisionEntity>): CockpitStats {
        if (decisions.isEmpty()) return CockpitStats()
        val accepted = decisions.filter {
            DecisionType.fromKey(it.decisionKey).isPositive
        }
        val declined = decisions.filter {
            DecisionType.fromKey(it.decisionKey).isNegative
        }
        val totalValue = accepted.mapNotNull { it.priceJod }.sum()
        val avgFare = if (accepted.isNotEmpty()) {
            val priced = accepted.mapNotNull { it.priceJod }
            if (priced.isNotEmpty()) priced.average() else 0.0
        } else 0.0
        val rate = ((accepted.size.toDouble() / decisions.size.toDouble()) * 100.0).toInt()
        return CockpitStats(
            acceptedCount = accepted.size,
            declinedCount = declined.size,
            totalAcceptedValueJod = totalValue,
            avgAcceptedFareJod = avgFare,
            acceptanceRatePercent = rate
        )
    }

    fun setMasterEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setMasterEnabled(enabled) }
    }

    fun setMode(mode: DecisionMode) {
        viewModelScope.launch { repo.setMode(mode) }
    }

    fun setMinPriceJod(price: Double) {
        viewModelScope.launch { repo.setMinPriceJod(price) }
    }

    fun setUseMaxPrice(enabled: Boolean) {
        viewModelScope.launch { repo.setUseMaxPrice(enabled) }
    }

    fun setMaxPriceJod(price: Double) {
        viewModelScope.launch { repo.setMaxPriceJod(price) }
    }

    fun setMaxPickupMinutes(minutes: Int) {
        viewModelScope.launch { repo.setMaxPickupMinutes(minutes) }
    }

    fun setUseMinJodPerMinute(enabled: Boolean) {
        viewModelScope.launch { repo.setUseMinJodPerMinute(enabled) }
    }

    fun setMinJodPerMinute(rate: Double) {
        viewModelScope.launch { repo.setMinJodPerMinute(rate) }
    }

    fun setActionDelayMs(delayMs: Int) {
        viewModelScope.launch { repo.setActionDelayMs(delayMs) }
    }

    fun setVibrateOnDecision(enabled: Boolean) {
        viewModelScope.launch { repo.setVibrateOnDecision(enabled) }
    }

    fun setNotifyOnDecision(enabled: Boolean) {
        viewModelScope.launch { repo.setNotifyOnDecision(enabled) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repo.setThemePreference(theme) }
    }

    fun toggleAppEnabled(appId: String, enabled: Boolean) {
        viewModelScope.launch { repo.toggleAppEnabled(appId, enabled) }
    }

    fun saveApp(app: SupportedAppEntity) {
        viewModelScope.launch { repo.saveApp(app) }
    }

    fun deleteCustomApp(appId: String) {
        viewModelScope.launch { repo.deleteCustomApp(appId) }
    }

    fun saveSimulatedDecision(
        app: SupportedAppEntity,
        parsed: ParsedOrder,
        result: DecisionResult
    ) {
        viewModelScope.launch {
            repo.recordDecision(
                app = app,
                parsed = parsed,
                result = result,
                isSimulated = true
            )
            if (uiState.value.config.vibrateOnDecision) {
                FeedbackNotifier.vibrate(getApplication(), result.matchesRules)
            }
        }
    }

    fun deleteDecision(id: Long) {
        viewModelScope.launch { repo.deleteDecision(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }
}
