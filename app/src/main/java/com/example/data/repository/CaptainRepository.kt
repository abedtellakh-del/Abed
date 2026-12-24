package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.OrderDecisionDao
import com.example.data.local.OrderDecisionEntity
import com.example.data.local.SupportedAppDao
import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionMode
import com.example.data.model.DecisionResult
import com.example.data.model.FilterConfig
import com.example.data.model.ParsedOrder
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow

class CaptainRepository(
    private val supportedAppDao: SupportedAppDao,
    private val orderDecisionDao: OrderDecisionDao,
    val preferences: FilterPreferencesRepository
) {
    val appsFlow: Flow<List<SupportedAppEntity>> = supportedAppDao.observeAllApps()
    val decisionsFlow: Flow<List<OrderDecisionEntity>> = orderDecisionDao.observeAllDecisions()
    val configFlow: Flow<FilterConfig> = preferences.configFlow

    suspend fun ensureSeededApps() {
        if (supportedAppDao.count() == 0) {
            supportedAppDao.upsertAll(AppDatabase.DEFAULT_APPS)
        }
    }

    suspend fun getEnabledAppsSnapshot(): List<SupportedAppEntity> =
        supportedAppDao.getEnabledAppsSnapshot()

    suspend fun toggleAppEnabled(appId: String, enabled: Boolean) =
        supportedAppDao.setEnabled(appId, enabled)

    suspend fun saveApp(app: SupportedAppEntity) =
        supportedAppDao.upsert(app)

    suspend fun deleteCustomApp(appId: String) =
        supportedAppDao.deleteCustomApp(appId)

    suspend fun recordDecision(
        app: SupportedAppEntity,
        parsed: ParsedOrder,
        result: DecisionResult,
        isSimulated: Boolean
    ): Long {
        val entity = OrderDecisionEntity(
            appId = app.id,
            appName = app.displayName,
            priceJod = parsed.priceJod,
            pickupMinutes = parsed.pickupMinutes,
            distanceKm = parsed.distanceKm,
            decisionKey = result.decision.storageKey,
            reasonAr = result.reasonAr,
            isSimulated = isSimulated,
            timestampMs = System.currentTimeMillis()
        )
        return orderDecisionDao.insert(entity)
    }

    suspend fun deleteDecision(id: Long) = orderDecisionDao.deleteById(id)

    suspend fun clearHistory() = orderDecisionDao.clearAll()

    suspend fun setMasterEnabled(enabled: Boolean) = preferences.setMasterEnabled(enabled)
    suspend fun setMode(mode: DecisionMode) = preferences.setMode(mode)
    suspend fun setMinPriceJod(price: Double) = preferences.setMinPriceJod(price)
    suspend fun setUseMaxPrice(enabled: Boolean) = preferences.setUseMaxPrice(enabled)
    suspend fun setMaxPriceJod(price: Double) = preferences.setMaxPriceJod(price)
    suspend fun setMaxPickupMinutes(minutes: Int) = preferences.setMaxPickupMinutes(minutes)
    suspend fun setUseMinJodPerMinute(enabled: Boolean) = preferences.setUseMinJodPerMinute(enabled)
    suspend fun setMinJodPerMinute(rate: Double) = preferences.setMinJodPerMinute(rate)
    suspend fun setActionDelayMs(delayMs: Int) = preferences.setActionDelayMs(delayMs)
    suspend fun setVibrateOnDecision(enabled: Boolean) = preferences.setVibrateOnDecision(enabled)
    suspend fun setNotifyOnDecision(enabled: Boolean) = preferences.setNotifyOnDecision(enabled)
    suspend fun setThemePreference(theme: ThemePreference) = preferences.setThemePreference(theme)
}
