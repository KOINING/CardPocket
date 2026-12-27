package com.koining.cardpocket.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@Serializable
private data class WrappedBiometricKey(
    val ivBase64: String,
    val encryptedVaultKeyBase64: String
)

/**
 * Hardware-backed Android Keystore + BiometricPrompt manager.
 * Wraps the derived AES-256 vault SecretKey so biometric unlock never stores the master password.
 */
class BiometricKeyManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val wrappedKeyFile: File
        get() = File(context.filesDir, WRAPPED_KEY_FILE)

    fun canUseBiometrics(): Boolean {
        val manager = BiometricManager.from(context)
        val status = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return status == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun hasEnrolledKey(): Boolean = wrappedKeyFile.exists() && wrappedKeyFile.length() > 0

    fun clearBiometricKey() {
        runCatching {
            if (wrappedKeyFile.exists()) wrappedKeyFile.delete()
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        }
    }

    fun enrollBiometricKey(
        activity: FragmentActivity,
        vaultKey: SecretKey,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!canUseBiometrics()) {
            onError("当前设备未录入或不支持强生物识别（指纹/面部）")
            return
        }

        val cipher = runCatching {
            val keystoreKey = generateFreshKeystoreKey()
            Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.ENCRYPT_MODE, keystoreKey)
            }
        }.getOrElse {
            onError("初始化生物识别安全密钥失败：${it.message}")
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val authCipher = result.cryptoObject?.cipher
                    if (authCipher == null) {
                        onError("生物识别加密对象不可用")
                        return
                    }
                    runCatching {
                        val encryptedKeyBytes = authCipher.doFinal(vaultKey.encoded)
                        val iv = authCipher.iv
                        val encoder = Base64.getEncoder()
                        val wrapped = WrappedBiometricKey(
                            ivBase64 = encoder.encodeToString(iv),
                            encryptedVaultKeyBase64 = encoder.encodeToString(encryptedKeyBytes)
                        )
                        wrappedKeyFile.writeText(json.encodeToString(wrapped), Charsets.UTF_8)
                    }.onSuccess {
                        onSuccess()
                    }.onFailure { err ->
                        clearBiometricKey()
                        onError("保存生物识别密钥失败：${err.message}")
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("开启生物识别解锁")
            .setSubtitle("验证指纹或面部，以通过硬件安全区保护卡包密钥")
            .setNegativeButtonText("取消")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    fun authenticateAndUnwrapKey(
        activity: FragmentActivity,
        onSuccess: (SecretKey) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasEnrolledKey()) {
            onError("尚未开启生物识别解锁，请先使用主密码解锁并在设置中开启")
            return
        }

        val wrapped = runCatching {
            json.decodeFromString<WrappedBiometricKey>(wrappedKeyFile.readText(Charsets.UTF_8))
        }.getOrElse {
            clearBiometricKey()
            onError("生物识别密钥数据已失效，请使用主密码解锁后重新开启")
            return
        }

        val cipher = runCatching {
            val keystoreKey = getExistingKeystoreKey()
                ?: error("系统密钥已失效")
            val iv = Base64.getDecoder().decode(wrapped.ivBase64)
            Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.DECRYPT_MODE, keystoreKey, GCMParameterSpec(128, iv))
            }
        }.getOrElse {
            clearBiometricKey()
            onError("系统生物识别信息已变更，请使用主密码解锁后重新开启")
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val authCipher = result.cryptoObject?.cipher
                    if (authCipher == null) {
                        onError("生物识别解密对象不可用")
                        return
                    }
                    runCatching {
                        val encryptedKeyBytes = Base64.getDecoder().decode(wrapped.encryptedVaultKeyBase64)
                        val rawVaultKey = authCipher.doFinal(encryptedKeyBytes)
                        SecretKeySpec(rawVaultKey, "AES")
                    }.onSuccess { unwrappedKey ->
                        onSuccess(unwrappedKey)
                    }.onFailure {
                        onError("生物识别解密失败，请改用主密码解锁")
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("解锁 CardPocket 卡包")
            .setSubtitle("请验证指纹或面部以解密本地卡包")
            .setNegativeButtonText("使用主密码")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    private fun generateFreshKeystoreKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun getExistingKeystoreKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "cardpocket_biometric_wrap_key_v1"
        private const val WRAPPED_KEY_FILE = "biometric_key.enc"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
