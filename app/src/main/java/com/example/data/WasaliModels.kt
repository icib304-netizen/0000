package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

enum class OrderKind(val value: String) {
    RIDE("ride"),
    BUY("buy"),
    DELIVER("deliver");

    companion object {
        fun from(raw: String?): OrderKind =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: DELIVER
    }
}

enum class OrderStatus(val dbValue: String, val stepIndex: Int) {
    PENDING_PRICE("pending_price", 0),
    AWAITING_PAYMENT("awaiting_payment", 0),
    PENDING_TRANSFER("pending_transfer", 0),
    CONFIRMED("confirmed", 0),
    PREPARING("preparing", 1),
    PICKED_UP("picked_up", 1),
    ON_THE_WAY("on_the_way", 2),
    ARRIVED("arrived", 3),
    DELIVERED("delivered", 3),
    CANCELLED("cancelled", -1),
    REJECTED("rejected", -1);

    val isActiveOnHome: Boolean
        get() = this != DELIVERED && this != CANCELLED && this != REJECTED

    val isFinished: Boolean
        get() = this == DELIVERED || this == CANCELLED || this == REJECTED

    val isLiveTrackable: Boolean
        get() = this != DELIVERED && this != CANCELLED && this != REJECTED

    val isTransit: Boolean
        get() = this == CONFIRMED || this == PREPARING || this == PICKED_UP || this == ON_THE_WAY || this == ARRIVED

    val isWaitingPayment: Boolean
        get() = this == AWAITING_PAYMENT || this == PENDING_TRANSFER

    val arabicLabel: String
        get() = when (this) {
            PENDING_PRICE -> "مستني صاحب الشغل يحدد السعر"
            AWAITING_PAYMENT -> "مستني دفع سعر التوصيل"
            PENDING_TRANSFER -> "مستني تأكيد التحويل"
            CONFIRMED -> "مندوب في الطريق لاستلام الطلب"
            PREPARING, PICKED_UP -> "الطلب اتحضر"
            ON_THE_WAY -> "المندوب في الطريق إليك"
            ARRIVED -> "المندوب وصل"
            DELIVERED -> "تم التسليم"
            CANCELLED -> "تم الإلغاء"
            REJECTED -> "مرفوض"
        }

    companion object {
        fun fromDb(raw: String?): OrderStatus = when (raw?.trim()?.lowercase()) {
            "draft", "pending_price" -> PENDING_PRICE
            "awaiting_payment", "pending_payment" -> AWAITING_PAYMENT
            "pending_transfer" -> PENDING_TRANSFER
            "confirmed" -> CONFIRMED
            "preparing" -> PREPARING
            "picked_up" -> PICKED_UP
            "on_the_way" -> ON_THE_WAY
            "arrived" -> ARRIVED
            "delivered" -> DELIVERED
            "cancelled" -> CANCELLED
            "rejected" -> REJECTED
            else -> PENDING_PRICE
        }
    }
}

data class WasaliSession(
    val userId: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String?,
    val role: String = "customer",
    val fullName: String = "",
    val phone: String = "",
)

data class WasaliOrder(
    val uuid: String,
    val orderNo: String,
    val kind: OrderKind,
    val title: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val status: OrderStatus,
    val price: Double?,
    val paymentMethod: String,
    val approved: Boolean,
    val courierId: String?,
    val createdAtRaw: String?,
    val customerPhone: String = "",
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val dropoffLat: Double? = null,
    val dropoffLng: Double? = null,
    val rejectionReason: String? = null,
    val confirmedAt: String? = null,
    val preparingAt: String? = null,
    val pickedUpAt: String? = null,
    val onTheWayAt: String? = null,
    val arrivedAt: String? = null,
    val deliveredAt: String? = null,
    val priceAgreedAt: String? = null,
    val paymentRef: String? = null,
    val pickupNotes: String? = null,
    val dropoffNotes: String? = null,
    val shopPhone: String? = null,
    val updatedAtRaw: String? = null,
    val customerId: String? = null,
    val customerName: String = "",
) {
    val shortId: String
        get() = "#${orderNo.removePrefix("#").removePrefix("WS-")}"

    val displayOrderNo: String
        get() {
            val clean = orderNo.removePrefix("#")
            return if (clean.startsWith("WS-", ignoreCase = true) || clean.isBlank()) clean else "WS-$clean"
        }

    val isOnlineMethod: Boolean
        get() = paymentMethod == "etisalat" || paymentMethod == "vodafone" || paymentMethod == "instapay"
}

data class CourierAccountDetails(
    val fullName: String = "مندوب",
    val phone: String = "",
    val code: String = "—",
    val active: Boolean = true,
    val vehicle: String = "مندوب توصيل",
    val isAvailable: Boolean = true,
)

data class CourierInfo(
    val name: String = "مفيش مندوب لسه",
    val letter: String = "؟",
    val rating: String? = null,
    val reviews: String? = null,
    val vehicle: String = "هنبلغك أول ما مندوب يستلم",
    val phone: String = "",
    val isAssigned: Boolean = false,
)

data class CourierLocationPing(
    val lat: Double,
    val lng: Double,
    val heading: Double? = null,
    val speed: Double? = null,
    val updatedAtMillis: Long,
)

data class DrivingLeg(
    val durationSeconds: Double,
    val distanceMeters: Double,
    val isStraightLineFallback: Boolean,
)

data class WasaliShopSettings(
    val area: String = WasaliConfig.DEFAULT_AREA,
    val scope: String = WasaliConfig.DEFAULT_SCOPE,
    val hours: String = WasaliConfig.DEFAULT_HOURS,
    val whatsapp: String = WasaliConfig.DEFAULT_WHATSAPP,
)

data class AccountProfile(
    val fullName: String = "",
    val phone: String = "",
    val place: String = WasaliConfig.DEFAULT_AREA,
)

data class SavedAddress(
    val label: String,
    val details: String,
)

enum class PayMethodType(val key: String) {
    ETISALAT("etisalat"),
    INSTAPAY("instapay"),
    VODAFONE("vodafone");

    companion object {
        fun from(raw: String?): PayMethodType =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ETISALAT
    }
}

data class PaymentSettings(
    val holderName: String = "",
    val etisalatNumber: String = "",
    val vodafoneNumber: String = "",
    val instapayHandle: String = "",
    val etisalatName: String = "",
    val vodafoneName: String = "",
    val instapayName: String = "",
    val instructions: String = "",
    val cashEnabled: Boolean = true,
    val serviceArea: String = "",
    val deliveryScope: String = "",
    val workingHours: String = "",
    val whatsappNumber: String = "",
) {
    fun valueFor(method: PayMethodType): String = when (method) {
        PayMethodType.ETISALAT -> etisalatNumber.trim()
        PayMethodType.VODAFONE -> vodafoneNumber.trim()
        PayMethodType.INSTAPAY -> instapayHandle.trim()
    }

    fun isValidFor(method: PayMethodType): Boolean {
        val cleaned = valueFor(method).replace(" ", "")
        if (cleaned.isBlank()) return false
        return if (method == PayMethodType.INSTAPAY) {
            cleaned.length >= 3
        } else {
            WALLET_PHONE_REGEX.matches(cleaned)
        }
    }

    companion object {
        private val WALLET_PHONE_REGEX = Regex("""^01[0125]\d{8}$""")
    }
}

data class PendingPaymentProof(
    val id: String,
    val orderId: String,
    val senderPhone: String,
    val receiptPath: String?,
    val status: String,
)

data class AdminCourierItem(
    val id: String,
    val name: String,
    val phone: String,
    val vehicle: String,
    val available: Boolean,
)

data class AdminCustomerItem(
    val id: String,
    val name: String,
    val phone: String,
    val createdAtRaw: String?,
)

data class AdminStatsSnapshot(
    val todayOrdersCount: Int = 0,
    val todayNeedPriceCount: Int = 0,
    val confirmedTodayAmount: Double = 0.0,
    val confirmedTodayCount: Int = 0,
    val cashWithCouriersAmount: Double = 0.0,
    val cashWithCouriersCount: Int = 0,
    val pendingPriceCount: Int = 0,
    val pendingTransferCount: Int = 0,
)

object WasaliFormatters {
    private val COORDINATE_REGEX = Regex("""^-?\d+(\.\d+)?\s*,\s*-?\d+(\.\d+)?$""")
    private val EGYPT_PHONE_REGEX = Regex("""^01\d{9}$""")
    private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

    private val ISO_PATTERNS = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss",
    )

    /**
     * Canonical phone-to-email rule matching the Supabase server contract:
     * strip non-digits, drop leading 00, normalize 12-digit 20xxxxxxxxxx and 10-digit 1xxxxxxxxx,
     * require 11 digits starting with 01.
     */
    fun wasaliEmail(rawPhone: String?): String? {
        var digits = (rawPhone ?: "").filter { it.isDigit() }
        if (digits.startsWith("00")) digits = digits.drop(2)
        if (digits.length == 12 && digits.startsWith("20")) digits = "0" + digits.drop(2)
        if (digits.length == 10 && digits.startsWith("1")) digits = "0$digits"
        return if (EGYPT_PHONE_REGEX.matches(digits)) "$digits@phone.wasali.app" else null
    }

    fun addressText(raw: String?): String {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty() || COORDINATE_REGEX.matches(text)) {
            return "الموقع متحدد على الخريطة"
        }
        return text
    }

    fun shortAddress(raw: String?, fallback: String): String {
        val part = raw?.split("،", ",")?.firstOrNull()?.trim().orEmpty()
        return part.ifBlank { fallback }
    }

    fun toArabicDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') append(ARABIC_DIGITS[ch - '0']) else append(ch)
        }
    }

    /**
     * Formats money amount alone in Arabic-Indic digits; whole pounds omit decimals.
     */
    fun moneyNum(value: Double?): String {
        if (value == null || !value.isFinite()) return ""
        val rounded = (value * 100.0).roundToLong()
        val formatted = if (rounded % 100L == 0L) {
            (rounded / 100L).toString()
        } else {
            val whole = rounded / 100L
            val frac = abs(rounded % 100L).toString().padStart(2, '0').trimEnd('0')
            "$whole.$frac"
        }
        return toArabicDigits(formatted)
    }

    fun moneyText(value: Double?): String {
        val num = moneyNum(value)
        return if (num.isBlank()) "" else "$num ج.م"
    }

    /**
     * Fixes transposed Egypt coordinate pairs (HTML contract `fixPair`).
     */
    fun fixCoordinatePair(rawLat: Double?, rawLng: Double?): GeoPoint? {
        if (rawLat == null || rawLng == null) return null
        if (!rawLat.isFinite() || !rawLng.isFinite()) return null
        if (rawLat == 0.0 && rawLng == 0.0) return null
        return when {
            abs(rawLat) > 90.0 -> GeoPoint(lat = rawLng, lng = rawLat)
            rawLat > rawLng && rawLat > 22.0 && rawLat < 32.0 && rawLng > 22.0 && rawLng < 32.0 ->
                GeoPoint(lat = rawLng, lng = rawLat)
            else -> GeoPoint(lat = rawLat, lng = rawLng)
        }
    }

    fun parseIsoMillis(raw: String?): Long? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null
        // Normalize variable fractional digits (e.g. .123456+00:00 -> .123+00:00)
        val normalized = text.replace(Regex("""\.(\d{3})\d+"""), ".$1")
        for (pattern in ISO_PATTERNS) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (!pattern.endsWith("X")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                sdf.parse(normalized)?.time
            }.getOrNull()?.let { return it }
        }
        return null
    }

    fun formatArabicClockTime(epochMillis: Long?): String {
        if (epochMillis == null) return ""
        return runCatching {
            val sdf = SimpleDateFormat("hh:mm a", Locale("ar", "EG"))
            toArabicDigits(sdf.format(Date(epochMillis)))
        }.getOrDefault("")
    }

    fun formatArabicClockTime(isoTimestamp: String?): String =
        formatArabicClockTime(parseIsoMillis(isoTimestamp))

    fun formatCourierAgo(seconds: Long): String {
        if (seconds < 60L) {
            return "${toArabicDigits(seconds.coerceAtLeast(0L).toString())} ثانية"
        }
        val minutes = ((seconds + 30L) / 60L).coerceAtLeast(1L)
        return "${toArabicDigits(minutes.toString())} ${if (minutes <= 10L) "دقايق" else "دقيقة"}"
    }
}
