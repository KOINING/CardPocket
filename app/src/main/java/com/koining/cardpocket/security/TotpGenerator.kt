package com.koining.cardpocket.security

import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.pow

data class TotpCode(
    val code: String,
    val formattedCode: String,
    val remainingSeconds: Int,
    val periodSeconds: Int,
    val progress: Float
)

/**
 * RFC 6238 Time-based One-Time Password (TOTP) generator.
 * Supports Base32 secrets as well as otpauth://totp/... URIs.
 */
object TotpGenerator {
    private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    const val DEFAULT_PERIOD_SECONDS = 30
    const val DEFAULT_DIGITS = 6

    /**
     * Extracts the raw Base32 secret from either a plain secret string
     * or an otpauth://totp/... URI.
     */
    fun extractSecret(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("otpauth://", ignoreCase = true)) {
            val queryIndex = trimmed.indexOf('?')
            if (queryIndex >= 0 && queryIndex + 1 < trimmed.length) {
                val params = trimmed.substring(queryIndex + 1).split('&')
                for (param in params) {
                    val eqIdx = param.indexOf('=')
                    if (eqIdx > 0) {
                        val key = param.substring(0, eqIdx).lowercase()
                        if (key == "secret") {
                            return param.substring(eqIdx + 1).trim()
                        }
                    }
                }
            }
            return ""
        }
        return trimmed
    }

    fun decodeBase32(secret: String): ByteArray {
        val cleaned = secret
            .uppercase()
            .replace(" ", "")
            .replace("-", "")
            .trimEnd('=')
        require(cleaned.isNotEmpty()) { "TOTP 密钥不能为空" }

        val output = ByteArray((cleaned.length * 5) / 8)
        var buffer = 0
        var bitsLeft = 0
        var outIndex = 0

        for (ch in cleaned) {
            val value = BASE32_ALPHABET.indexOf(ch)
            require(value >= 0) { "TOTP 密钥包含无效 Base32 字符: $ch" }
            buffer = (buffer shl 5) or value
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                if (outIndex < output.size) {
                    output[outIndex++] = ((buffer shr bitsLeft) and 0xFF).toByte()
                }
            }
        }
        require(output.isNotEmpty()) { "TOTP 密钥长度不足" }
        return output
    }

    fun isValidSecret(input: String): Boolean {
        val raw = extractSecret(input)
        if (raw.isBlank()) return false
        return runCatching { decodeBase32(raw) }.isSuccess
    }

    fun generateCode(
        secretInput: String,
        nowMillis: Long = System.currentTimeMillis(),
        periodSeconds: Int = DEFAULT_PERIOD_SECONDS,
        digits: Int = DEFAULT_DIGITS,
        algorithm: String = "HmacSHA1"
    ): Result<TotpCode> = runCatching {
        val rawSecret = extractSecret(secretInput)
        val keyBytes = decodeBase32(rawSecret)
        val timeSeconds = nowMillis / 1000L
        val counter = timeSeconds / periodSeconds
        val remaining = periodSeconds - (timeSeconds % periodSeconds).toInt()
        val progress = remaining.toFloat() / periodSeconds.toFloat()

        val data = ByteBuffer.allocate(8).putLong(counter).array()
        val mac = Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(keyBytes, algorithm))
        val hash = mac.doFinal(data)

        val offset = hash[hash.lastIndex].toInt() and 0x0F
        val binary =
            ((hash[offset].toInt() and 0x7F) shl 24) or
                ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                (hash[offset + 3].toInt() and 0xFF)

        val modulo = 10.0.pow(digits).toInt()
        val otp = (binary % modulo).toString().padStart(digits, '0')
        val formatted = if (digits == 6) "${otp.substring(0, 3)} ${otp.substring(3)}" else otp

        TotpCode(
            code = otp,
            formattedCode = formatted,
            remainingSeconds = remaining,
            periodSeconds = periodSeconds,
            progress = progress
        )
    }
}
