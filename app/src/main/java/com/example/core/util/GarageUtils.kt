package com.example.core.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Exact INR currency formatting using Indian numbering groups (e.g. ₹1,48,600)
 * and BigDecimal precision backed by integer paise storage.
 */
object CurrencyFormatter {

    fun rupeesToPaise(rupeesText: String): Long {
        val cleaned = rupeesText.replace(",", "").replace("₹", "").trim()
        if (cleaned.isEmpty()) return 0L
        return try {
            BigDecimal(cleaned)
                .multiply(BigDecimal(100))
                .setScale(0, RoundingMode.HALF_UP)
                .toLong()
        } catch (_: NumberFormatException) {
            0L
        }
    }

    fun rupeesToPaise(amount: Double): Long {
        return BigDecimal.valueOf(amount)
            .multiply(BigDecimal(100))
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    }

    fun paiseToRupeesInput(paise: Long): String {
        val bd = BigDecimal(paise).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        return if (bd.stripTrailingZeros().scale() <= 0) {
            bd.toBigInteger().toString()
        } else {
            bd.toPlainString()
        }
    }

    fun formatInr(paise: Long, symbol: String = "₹", showDecimalsIfAny: Boolean = true): String {
        val isNegative = paise < 0
        val absPaise = abs(paise)
        val wholeRupees = absPaise / 100
        val remPaise = absPaise % 100

        val formattedWhole = formatIndianInteger(wholeRupees)
        val decimalPart = if (showDecimalsIfAny && remPaise > 0) {
            "." + remPaise.toString().padStart(2, '0')
        } else {
            ""
        }
        val prefix = if (isNegative) "-$symbol" else symbol
        return "$prefix$formattedWhole$decimalPart"
    }

    private fun formatIndianInteger(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val groupedRest = StringBuilder()
        var i = rest.length
        while (i > 0) {
            val start = (i - 2).coerceAtLeast(0)
            if (groupedRest.isNotEmpty()) groupedRest.insert(0, ',')
            groupedRest.insert(0, rest.substring(start, i))
            i = start
        }
        return "$groupedRest,$lastThree"
    }

    fun calculateTaxPaise(taxableAmountPaise: Long, taxPercent: Int): Long {
        if (taxPercent <= 0 || taxableAmountPaise <= 0) return 0L
        return BigDecimal(taxableAmountPaise)
            .multiply(BigDecimal(taxPercent))
            .divide(BigDecimal(100), 0, RoundingMode.HALF_UP)
            .toLong()
    }
}

object DateFormatter {
    private val fullDate = SimpleDateFormat("EEEE, d MMM yyyy", Locale.ENGLISH)
    private val shortDate = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    private val numericDate = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
    private val timeOnly = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    private val dateTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    private val monthYear = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)
    private val monthShort = SimpleDateFormat("MMM", Locale.ENGLISH)
    private val dayLabel = SimpleDateFormat("EEE", Locale.ENGLISH)

    fun formatFullDate(millis: Long): String = fullDate.format(Date(millis))
    fun formatShortDate(millis: Long): String = shortDate.format(Date(millis))
    fun formatNumericDate(millis: Long): String = numericDate.format(Date(millis))
    fun formatTime(millis: Long): String = timeOnly.format(Date(millis))
    fun formatDateTime(millis: Long): String = dateTime.format(Date(millis))
    fun formatMonthYear(millis: Long): String = monthYear.format(Date(millis))
    fun formatMonthShort(millis: Long): String = monthShort.format(Date(millis))
    fun formatDayLabel(millis: Long): String = dayLabel.format(Date(millis))

    fun startOfTodayMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun startOfWeekMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }.timeInMillis
    }

    fun startOfMonthMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun startOfYearMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun greetingPrefix(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}

object AuthConfig {
    const val AUTHORIZED_EMAIL = "aryanbh84@gmail.com"
    const val PBKDF2_ITERATIONS = 120_000
    const val PBKDF2_KEY_BITS = 256
    private const val SALT_PREFIX = "GarageOS::RaviAutoCenter::AuthSalt::"

    // Pre-computed PBKDF2-HMAC-SHA1 (120,000 iterations, 256-bit) digest for the authorized owner account
    const val INITIAL_OWNER_PASSWORD_HASH =
        "f411a40bec58fff3a9397547338269522b6561571b379946b2e404ddc4342106"

    fun normalizeEmail(raw: String): String = raw.trim().lowercase(Locale.ENGLISH)

    fun isAuthorizedEmail(raw: String): Boolean =
        normalizeEmail(raw) == AUTHORIZED_EMAIL

    fun saltForEmail(email: String): ByteArray =
        "$SALT_PREFIX${normalizeEmail(email)}".toByteArray(Charsets.UTF_8)
}

object PasswordHasher {
    fun hashPassword(password: String, email: String = AuthConfig.AUTHORIZED_EMAIL): String {
        val spec = javax.crypto.spec.PBEKeySpec(
            password.toCharArray(),
            AuthConfig.saltForEmail(email),
            AuthConfig.PBKDF2_ITERATIONS,
            AuthConfig.PBKDF2_KEY_BITS
        )
        return try {
            val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
            val bytes = factory.generateSecret(spec).encoded
            bytes.joinToString("") { "%02x".format(it) }
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(
        password: String,
        expectedHash: String,
        email: String = AuthConfig.AUTHORIZED_EMAIL
    ): Boolean {
        if (!AuthConfig.isAuthorizedEmail(email)) return false
        val actualBytes = hashPassword(password, email).toByteArray(Charsets.UTF_8)
        val expectedBytes = expectedHash.lowercase(Locale.ENGLISH).toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actualBytes, expectedBytes)
    }
}

object RegNumberNormalizer {
    /**
     * Normalizes Indian two-wheeler registration numbers to clean uppercase spacing
     * e.g. "pb10hd4821" -> "PB 10 HD 4821" or preserves trimmed uppercase formatting.
     */
    fun normalize(raw: String): String {
        val compact = raw.trim().uppercase(Locale.ENGLISH).replace(Regex("\\s+"), "")
        val match = Regex("^([A-Z]{2})(\\d{1,2})([A-Z]{1,3})(\\d{1,4})$").matchEntire(compact)
        return if (match != null) {
            val (state, rto, series, number) = match.destructured
            "$state $rto $series $number"
        } else {
            raw.trim().uppercase(Locale.ENGLISH).replace(Regex("\\s+"), " ")
        }
    }

    fun compactKey(raw: String): String =
        raw.trim().uppercase(Locale.ENGLISH).replace(Regex("[^A-Z0-9]"), "")
}
