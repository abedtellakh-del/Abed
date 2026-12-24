package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supported_apps")
data class SupportedAppEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val packageName: String,
    val brandColorHex: Long,
    val isEnabled: Boolean = true,
    val acceptKeywords: String = "قبول,موافقة,أوافق,قبول الطلب,قبول الرحلة,Accept,Confirm",
    val declineKeywords: String = "رفض,تخطي,إلغاء,غير مناسب,تجاهل,Decline,Reject,Skip",
    val customMinPriceJod: Double? = null,
    val customMaxMinutes: Int? = null,
    val isBuiltIn: Boolean = false,
    val altPackageHints: String = ""
) {
    fun acceptKeywordList(): List<String> =
        acceptKeywords.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun declineKeywordList(): List<String> =
        declineKeywords.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun allPackageMatchers(): List<String> =
        (listOf(packageName) + altPackageHints.split(","))
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
}

@Entity(tableName = "order_decisions")
data class OrderDecisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appId: String,
    val appName: String,
    val priceJod: Double?,
    val pickupMinutes: Int?,
    val distanceKm: Double?,
    val decisionKey: String,
    val reasonAr: String,
    val isSimulated: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)
