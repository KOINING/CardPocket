package com.koining.cardpocket.security

import kotlinx.serialization.Serializable
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class EncryptedPayload(
    val version: Int = CryptoEngine.PAYLOAD_VERSION,
    val kdf: String = CryptoEngine.KDF_ALGORITHM,
    val iterations: Int = CryptoEngine.DEFAULT_ITERATIONS,
    val saltBase64: String,
    val ivBase64: String,
    val cipherTextBase64: String
)

object CryptoEngine {
    const val PAYLOAD_VERSION = 1
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
    const val DEFAULT_ITERATIONS = 120_000
    const val KEY_LENGTH_BITS = 256
    const val SALT_LENGTH_BYTES = 16
    const val IV_LENGTH_BYTES = 12
    const val GCM_TAG_LENGTH_BITS = 128

    private val secureRandom = SecureRandom()

    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    fun generateIv(): ByteArray {
        val iv = ByteArray(IV_LENGTH_BYTES)
        secureRandom.nextBytes(iv)
        return iv
    }

    fun deriveKey(
        password: CharArray,
        salt: ByteArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): SecretKey {
        val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
            val keyBytes = factory.generateSecret(spec).encoded
            SecretKeySpec(keyBytes, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    fun encrypt(plaintext: ByteArray, key: SecretKey): Pair<ByteArray, ByteArray> {
        val iv = generateIv()
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key, spec)
        val cipherText = cipher.doFinal(plaintext)
        return iv to cipherText
    }

    fun decrypt(cipherText: ByteArray, iv: ByteArray, key: SecretKey): ByteArray {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        return cipher.doFinal(cipherText)
    }

    fun encryptToPayload(
        plaintext: String,
        key: SecretKey,
        salt: ByteArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): EncryptedPayload {
        val (iv, cipherText) = encrypt(plaintext.toByteArray(Charsets.UTF_8), key)
        val encoder = Base64.getEncoder()
        return EncryptedPayload(
            version = PAYLOAD_VERSION,
            kdf = KDF_ALGORITHM,
            iterations = iterations,
            saltBase64 = encoder.encodeToString(salt),
            ivBase64 = encoder.encodeToString(iv),
            cipherTextBase64 = encoder.encodeToString(cipherText)
        )
    }

    fun decryptFromPayload(payload: EncryptedPayload, key: SecretKey): String {
        val decoder = Base64.getDecoder()
        val iv = decoder.decode(payload.ivBase64)
        val cipherText = decoder.decode(payload.cipherTextBase64)
        val plainBytes = decrypt(cipherText, iv, key)
        return plainBytes.toString(Charsets.UTF_8)
    }

    fun encryptWithPassword(
        plaintext: String,
        password: CharArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): EncryptedPayload {
        val salt = generateSalt()
        val key = deriveKey(password, salt, iterations)
        return encryptToPayload(plaintext, key, salt, iterations)
    }

    fun decryptWithPassword(payload: EncryptedPayload, password: CharArray): String {
        val decoder = Base64.getDecoder()
        val salt = decoder.decode(payload.saltBase64)
        val key = deriveKey(password, salt, payload.iterations)
        return decryptFromPayload(payload, key)
    }
}
