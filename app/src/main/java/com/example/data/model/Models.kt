package com.example.data.model

enum class DecisionMode(val storageKey: String, val labelAr: String, val descriptionAr: String) {
    AUTO_BOTH("auto_both", "ذكي كامل", "يقبل الطلبات المطابقة ويرفض الباقي تلقائياً"),
    ACCEPT_ONLY("accept_only", "قبول فقط", "يقبل المطابق ويترك الطلبات الأخرى دون رفض"),
    NOTIFY_ONLY("notify_only", "إشعار فقط", "يحلل الطلب ويعرض تنبيهاً دون أي نقر على الشاشة");

    companion object {
        fun fromKey(key: String?): DecisionMode =
            entries.firstOrNull { it.storageKey == key } ?: AUTO_BOTH
    }
}

enum class DecisionType(val storageKey: String, val labelAr: String) {
    ACCEPTED("ACCEPTED", "تمت الموافقة"),
    DECLINED("DECLINED", "تم الرفض"),
    NOTIFY_ACCEPT("NOTIFY_ACCEPT", "تنبيه: مطابق"),
    NOTIFY_DECLINE("NOTIFY_DECLINE", "تنبيه: غير مطابق");

    val isPositive: Boolean get() = this == ACCEPTED || this == NOTIFY_ACCEPT
    val isNegative: Boolean get() = this == DECLINED || this == NOTIFY_DECLINE

    companion object {
        fun fromKey(key: String): DecisionType =
            entries.firstOrNull { it.storageKey == key } ?: NOTIFY_DECLINE
    }
}

enum class ThemePreference(val storageKey: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    DARK("dark", "ليلي"),
    LIGHT("light", "نهاري");

    companion object {
        fun fromKey(key: String?): ThemePreference =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

data class FilterConfig(
    val isMasterEnabled: Boolean = false,
    val mode: DecisionMode = DecisionMode.AUTO_BOTH,
    val minPriceJod: Double = 2.50,
    val useMaxPrice: Boolean = false,
    val maxPriceJod: Double = 25.00,
    val maxPickupMinutes: Int = 10,
    val useMinJodPerMinute: Boolean = true,
    val minJodPerMinute: Double = 0.25,
    val actionDelayMs: Int = 900,
    val vibrateOnDecision: Boolean = true,
    val notifyOnDecision: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM
)

data class ParsedOrder(
    val priceJod: Double?,
    val pickupMinutes: Int?,
    val distanceKm: Double?,
    val rawText: String,
    val detectedAcceptKeyword: String? = null,
    val detectedDeclineKeyword: String? = null
)

data class DecisionResult(
    val decision: DecisionType,
    val matchesRules: Boolean,
    val reasonAr: String,
    val effectiveMinPrice: Double,
    val effectiveMaxMinutes: Int,
    val jodPerMinute: Double?
)
