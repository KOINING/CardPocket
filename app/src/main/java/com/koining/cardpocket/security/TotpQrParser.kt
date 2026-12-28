package com.koining.cardpocket.security

import java.net.URLDecoder

/**
 * Parses an `otpauth://totp/...` URI (or raw Base32 secret) from a scanned QR code.
 */
object TotpQrParser {
    private val base32Regex = Regex("^[A-Z2-7]{16,}$")

    data class ParsedTotpQr(
        val secret: String,
        val issuer: String = "",
        val accountLabel: String = ""
    )

    fun parse(rawContent: String?): ParsedTotpQr? {
        val trimmed = rawContent?.trim().orEmpty()
        if (trimmed.isEmpty()) return null

        if (trimmed.startsWith("otpauth://", ignoreCase = true)) {
            val queryStart = trimmed.indexOf('?')
            if (queryStart < 0) return null
            val headerPart = trimmed.substring(0, queryStart)
            val queryPart = trimmed.substring(queryStart + 1)

            val labelRaw = headerPart.substringAfter("://", "")
                .substringAfter('/', "")
            val decodedLabel = runCatching { URLDecoder.decode(labelRaw, "UTF-8") }.getOrDefault(labelRaw)

            val params = mutableMapOf<String, String>()
            for (pair in queryPart.split('&')) {
                val eq = pair.indexOf('=')
                if (eq <= 0) continue
                val key = pair.substring(0, eq).lowercase()
                val valueRaw = pair.substring(eq + 1)
                val value = runCatching { URLDecoder.decode(valueRaw, "UTF-8") }.getOrDefault(valueRaw)
                params[key] = value
            }

            val normalizedSecret = normalizeSecret(params["secret"].orEmpty())
            if (normalizedSecret.isEmpty()) return null
            return ParsedTotpQr(
                secret = normalizedSecret,
                issuer = params["issuer"].orEmpty(),
                accountLabel = decodedLabel
            )
        }

        val normalized = normalizeSecret(trimmed)
        return if (base32Regex.matches(normalized)) {
            ParsedTotpQr(secret = normalized)
        } else {
            null
        }
    }

    private fun normalizeSecret(raw: String): String =
        raw.uppercase()
            .replace(" ", "")
            .replace("-", "")
            .trimEnd('=')
            .filter { it in 'A'..'Z' || it in '2'..'7' }
}
