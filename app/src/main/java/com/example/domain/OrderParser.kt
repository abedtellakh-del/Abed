package com.example.domain

import com.example.data.model.ParsedOrder
import java.util.Locale

object OrderParser {

    private val ARABIC_DIGIT_MAP = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9',
        '٫' to '.'
    )

    private val PRICE_PATTERNS = listOf(
        Regex("""(\d+(?:[.,]\d{1,2})?)\s*(?:د\.?\s*أ|د\.?\s*ا|دينار|دنانير|JOD|JD)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(?:JOD|JD)\s*(\d+(?:[.,]\d{1,2})?)""", RegexOption.IGNORE_CASE),
        Regex("""(?:السعر|الأجرة|القيمة|الرحلة|fare|price|total)\s*[:\-]?\s*(\d+(?:[.,]\d{1,2})?)""", RegexOption.IGNORE_CASE)
    )

    private val ETA_PATTERNS = listOf(
        Regex("""(\d{1,2})\s*(?:دقيقة|دقائق|دقيق|mins?|minutes?)\b""", RegexOption.IGNORE_CASE),
        Regex("""(?:يبعد|الوصول|خلال|المدة|ETA)\s*[:\-]?\s*(\d{1,2})\s*(?:د|دقيقة|دقائق|min|m)?\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(\d{1,2})\s*د\b""")
    )

    private val DISTANCE_PATTERNS = listOf(
        Regex("""(\d+(?:[.,]\d{1,2})?)\s*(?:كم|كيلو|كيلومتر|km)\b""", RegexOption.IGNORE_CASE)
    )

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(ARABIC_DIGIT_MAP[ch] ?: ch)
        }
        return sb.toString()
    }

    fun parse(
        rawText: String,
        acceptKeywords: List<String> = emptyList(),
        declineKeywords: List<String> = emptyList()
    ): ParsedOrder {
        val normalized = normalizeDigits(rawText)
        val price = extractPrice(normalized)
        val eta = extractEtaMinutes(normalized)
        val distance = extractDistanceKm(normalized)

        val lower = rawText.lowercase(Locale.ROOT)
        val matchedAccept = acceptKeywords.firstOrNull { kw ->
            kw.isNotBlank() && lower.contains(kw.lowercase(Locale.ROOT))
        }
        val matchedDecline = declineKeywords.firstOrNull { kw ->
            kw.isNotBlank() && lower.contains(kw.lowercase(Locale.ROOT))
        }

        return ParsedOrder(
            priceJod = price,
            pickupMinutes = eta,
            distanceKm = distance,
            rawText = rawText,
            detectedAcceptKeyword = matchedAccept,
            detectedDeclineKeyword = matchedDecline
        )
    }

    private fun extractPrice(text: String): Double? {
        for (regex in PRICE_PATTERNS) {
            val match = regex.find(text) ?: continue
            val value = match.groupValues.getOrNull(1)
                ?.replace(',', '.')
                ?.toDoubleOrNull()
            if (value != null && value in 0.25..250.0) {
                return value
            }
        }
        return null
    }

    private fun extractEtaMinutes(text: String): Int? {
        for (regex in ETA_PATTERNS) {
            val match = regex.find(text) ?: continue
            val value = match.groupValues.getOrNull(1)?.toIntOrNull()
            if (value != null && value in 1..120) {
                return value
            }
        }
        return null
    }

    private fun extractDistanceKm(text: String): Double? {
        for (regex in DISTANCE_PATTERNS) {
            val match = regex.find(text) ?: continue
            val value = match.groupValues.getOrNull(1)
                ?.replace(',', '.')
                ?.toDoubleOrNull()
            if (value != null && value in 0.1..200.0) {
                return value
            }
        }
        return null
    }

    fun formatJod(value: Double): String =
        String.format(Locale.US, "%.2f", value)

    fun formatKm(value: Double): String =
        String.format(Locale.US, "%.1f", value)
}
