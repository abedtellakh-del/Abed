package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DecisionMode
import com.example.data.model.FilterConfig
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.filterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "captain_filter_prefs"
)

class FilterPreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val MODE = stringPreferencesKey("decision_mode")
        val MIN_PRICE_JOD = doublePreferencesKey("min_price_jod")
        val USE_MAX_PRICE = booleanPreferencesKey("use_max_price")
        val MAX_PRICE_JOD = doublePreferencesKey("max_price_jod")
        val MAX_PICKUP_MINUTES = intPreferencesKey("max_pickup_minutes")
        val USE_MIN_JOD_PER_MIN = booleanPreferencesKey("use_min_jod_per_min")
        val MIN_JOD_PER_MIN = doublePreferencesKey("min_jod_per_min")
        val ACTION_DELAY_MS = intPreferencesKey("action_delay_ms")
        val VIBRATE_ON_DECISION = booleanPreferencesKey("vibrate_on_decision")
        val NOTIFY_ON_DECISION = booleanPreferencesKey("notify_on_decision")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    }

    val configFlow: Flow<FilterConfig> = context.filterDataStore.data.map { prefs ->
        FilterConfig(
            isMasterEnabled = prefs[Keys.MASTER_ENABLED] ?: false,
            mode = DecisionMode.fromKey(prefs[Keys.MODE]),
            minPriceJod = prefs[Keys.MIN_PRICE_JOD] ?: 2.50,
            useMaxPrice = prefs[Keys.USE_MAX_PRICE] ?: false,
            maxPriceJod = prefs[Keys.MAX_PRICE_JOD] ?: 25.00,
            maxPickupMinutes = prefs[Keys.MAX_PICKUP_MINUTES] ?: 10,
            useMinJodPerMinute = prefs[Keys.USE_MIN_JOD_PER_MIN] ?: true,
            minJodPerMinute = prefs[Keys.MIN_JOD_PER_MIN] ?: 0.25,
            actionDelayMs = prefs[Keys.ACTION_DELAY_MS] ?: 900,
            vibrateOnDecision = prefs[Keys.VIBRATE_ON_DECISION] ?: true,
            notifyOnDecision = prefs[Keys.NOTIFY_ON_DECISION] ?: true,
            themePreference = ThemePreference.fromKey(prefs[Keys.THEME_PREFERENCE])
        )
    }

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.filterDataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun setMode(mode: DecisionMode) {
        context.filterDataStore.edit { it[Keys.MODE] = mode.storageKey }
    }

    suspend fun setMinPriceJod(price: Double) {
        context.filterDataStore.edit { it[Keys.MIN_PRICE_JOD] = price.coerceIn(0.5, 50.0) }
    }

    suspend fun setUseMaxPrice(enabled: Boolean) {
        context.filterDataStore.edit { it[Keys.USE_MAX_PRICE] = enabled }
    }

    suspend fun setMaxPriceJod(price: Double) {
        context.filterDataStore.edit { it[Keys.MAX_PRICE_JOD] = price.coerceIn(2.0, 100.0) }
    }

    suspend fun setMaxPickupMinutes(minutes: Int) {
        context.filterDataStore.edit { it[Keys.MAX_PICKUP_MINUTES] = minutes.coerceIn(1, 60) }
    }

    suspend fun setUseMinJodPerMinute(enabled: Boolean) {
        context.filterDataStore.edit { it[Keys.USE_MIN_JOD_PER_MIN] = enabled }
    }

    suspend fun setMinJodPerMinute(rate: Double) {
        context.filterDataStore.edit { it[Keys.MIN_JOD_PER_MIN] = rate.coerceIn(0.05, 3.0) }
    }

    suspend fun setActionDelayMs(delayMs: Int) {
        context.filterDataStore.edit { it[Keys.ACTION_DELAY_MS] = delayMs.coerceIn(250, 3500) }
    }

    suspend fun setVibrateOnDecision(enabled: Boolean) {
        context.filterDataStore.edit { it[Keys.VIBRATE_ON_DECISION] = enabled }
    }

    suspend fun setNotifyOnDecision(enabled: Boolean) {
        context.filterDataStore.edit { it[Keys.NOTIFY_ON_DECISION] = enabled }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.filterDataStore.edit { it[Keys.THEME_PREFERENCE] = theme.storageKey }
    }
}
