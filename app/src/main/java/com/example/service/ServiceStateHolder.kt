package com.example.service

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ServiceStateHolder {
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _lastActivityText = MutableStateFlow<String?>(null)
    val lastActivityText: StateFlow<String?> = _lastActivityText.asStateFlow()

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    fun updateLastActivity(text: String) {
        _lastActivityText.value = text
    }

    fun isServiceEnabledInSettings(context: Context): Boolean {
        return try {
            val expectedComponent = ComponentName(
                context,
                OrderFilterAccessibilityService::class.java
            ).flattenToString()
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            enabledServices.split(':')
                .any { it.equals(expectedComponent, ignoreCase = true) }
        } catch (_: Exception) {
            false
        }
    }
}
