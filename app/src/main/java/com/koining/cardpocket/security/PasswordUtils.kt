package com.koining.cardpocket.security

import java.security.SecureRandom

data class PasswordGeneratorConfig(
    val length: Int = 16,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
    val excludeAmbiguous: Boolean = false
)

enum class PasswordStrength(val label: String, val score: Float) {
    WEAK("弱", 0.25f),
    FAIR("一般", 0.50f),
    GOOD("较强", 0.75f),
    STRONG("极强", 1.0f)
}

object PasswordUtils {
    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{}|;:,.<>?"
    private const val AMBIGUOUS = "0O1lI"

    private val secureRandom = SecureRandom()

    fun generatePassword(config: PasswordGeneratorConfig = PasswordGeneratorConfig()): String {
        val pools = mutableListOf<String>()
        fun filterPool(raw: String): String =
            if (config.excludeAmbiguous) raw.filterNot { it in AMBIGUOUS } else raw

        if (config.includeUppercase) pools += filterPool(UPPERCASE)
        if (config.includeLowercase) pools += filterPool(LOWERCASE)
        if (config.includeDigits) pools += filterPool(DIGITS)
        if (config.includeSymbols) pools += filterPool(SYMBOLS)

        val effectivePools = if (pools.isEmpty()) listOf(LOWERCASE, DIGITS) else pools
        val allChars = effectivePools.joinToString("")
        val targetLength = config.length.coerceIn(6, 64)

        val result = CharArray(targetLength)
        var index = 0

        // Ensure at least one char from each selected pool when length permits
        for (pool in effectivePools) {
            if (index < targetLength) {
                result[index++] = pool[secureRandom.nextInt(pool.length)]
            }
        }

        while (index < targetLength) {
            result[index++] = allChars[secureRandom.nextInt(allChars.length)]
        }

        // Cryptographic Fisher-Yates shuffle
        for (i in result.lastIndex downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = result[i]
            result[i] = result[j]
            result[j] = tmp
        }

        return String(result)
    }

    fun evaluateStrength(password: String): PasswordStrength {
        if (password.length < 6) return PasswordStrength.WEAK

        var points = 0
        if (password.length >= 8) points += 1
        if (password.length >= 12) points += 1
        if (password.length >= 16) points += 1
        if (password.any { it.isLowerCase() }) points += 1
        if (password.any { it.isUpperCase() }) points += 1
        if (password.any { it.isDigit() }) points += 1
        if (password.any { !it.isLetterOrDigit() }) points += 1

        return when {
            points <= 2 -> PasswordStrength.WEAK
            points <= 4 -> PasswordStrength.FAIR
            points <= 5 -> PasswordStrength.GOOD
            else -> PasswordStrength.STRONG
        }
    }

    fun normalizeCardNumber(raw: String): String =
        raw.filter { it.isDigit() }

    fun formatCardNumber(raw: String): String {
        val digits = normalizeCardNumber(raw)
        if (digits.isEmpty()) return raw.trim()
        return digits.chunked(4).joinToString(" ")
    }

    fun maskCardNumber(raw: String): String {
        val digits = normalizeCardNumber(raw)
        if (digits.isEmpty()) return "•••• •••• •••• ••••"
        if (digits.length <= 4) return "•••• $digits"
        if (digits.length <= 8) return "${digits.take(4)} ••••"
        val first4 = digits.take(4)
        val last4 = digits.takeLast(4)
        return "$first4 •••• •••• $last4"
    }

    fun maskSecret(raw: String): String =
        if (raw.isEmpty()) "" else "••••••••"
}
