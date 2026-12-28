package com.koining.cardpocket.security

import android.content.Context
import android.content.pm.PackageManager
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

enum class BiometricAuthMode {
    FINGERPRINT,
    ANY
}

@Serializable
private data class WrappedBiometricKey(
    val ivBase64: String,
    val encryptedVaultKeyBase64: String
)

/**
 * Hardware-backed Android Keystore + BiometricPrompt manager.
 * Keeps the derived AES-256 vault SecretKey wrapped by an Android Keystore key
 * and never stores the plaintext master password.
 */
class BiometricKeyManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val wrappedKeyFile: File
        get() = File(context.filesDir, WRAPPED_KEY_FILE)

    fun canUseBiometrics(): Boolean {
        val manager = BiometricManager.from(context)
        val status = manager.canAuthenticate(ALLOWED_AUTHENTICATORS)
        return status == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun canUseFingerprint(): Boolean {
        val manager = BiometricManager.from(context)
        val hasHardware = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        val strongReady = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
        return strongReady || (hasHardware && canUseBiometrics())
    }

    fun hasEnrolledKey(): Boolean = wrappedKeyFile.exists() && wrappedKeyFile.length() > 0

    fun clearBiometricKey() {
        runCatching {
            if (wrappedKeyFile.exists()) wrappedKeyFile.delete()
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
            if (keyStore.containsAlias(LEGACY_KEY_ALIAS)) {
                keyStore.deleteEntry(LEGACY_KEY_ALIAS)
            }
        }
    }

    fun enrollBiometricKey(
        activity: FragmentActivity,
        vaultKey: SecretKey,
        mode: BiometricAuthMode = BiometricAuthMode.ANY,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val allowed = authenticatorsFor(mode)
        if (BiometricManager.from(context).canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
            val msg = when (mode) {
                BiometricAuthMode.FINGERPRINT -> "当前设备未录入或不支持指纹识别"
                BiometricAuthMode.ANY -> "当前设备未录入或不支持生物识别"
            }
            onError(msg)
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    runCatching {
                        val keystoreKey = generateFreshKeystoreKey()
                        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                            init(Cipher.ENCRYPT_MODE, keystoreKey)
                        }
                        val encryptedKeyBytes = cipher.doFinal(vaultKey.encoded)
                        val iv = cipher.iv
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
                    if (isUserCancelError(errorCode)) return
                    onError(errString.toString())
                }
            }
        )

        val (title, subtitle) = when (mode) {
            BiometricAuthMode.FINGERPRINT -> "开启指纹解锁" to "请验证指纹以开启快速安全解锁"
            BiometricAuthMode.ANY -> "开启指纹解锁" to "请验证指纹以开启快速安全解锁"
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("取消")
            .setAllowedAuthenticators(allowed)
            .build()

        prompt.authenticate(promptInfo)
    }

    /**
     * Prompts biometric verification for revealing sensitive fields (PIN, CVV, passwords).
     * Works whenever the device has biometric hardware/enrollment, with a negative button to
     * fall back to the master password dialog.
     */
    fun authenticateForSensitiveView(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onUsePassword: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!canUseBiometrics()) {
            onUsePassword()
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    when (errorCode) {
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON -> onUsePassword()
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_CANCELED -> Unit
                        else -> onError(errString.toString())
                    }
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("使用主密码")
            .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
            .build()

        prompt.authenticate(promptInfo)
    }

    fun authenticateAndUnwrapKey(
        activity: FragmentActivity,
        mode: BiometricAuthMode = BiometricAuthMode.ANY,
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

        val keystoreKey = runCatching { getExistingKeystoreKey() }.getOrNull()
        if (keystoreKey == null) {
            clearBiometricKey()
            onError("生物识别密钥已更新，请使用主密码解锁后重新开启")
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    runCatching {
                        val iv = Base64.getDecoder().decode(wrapped.ivBase64)
                        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                            init(Cipher.DECRYPT_MODE, keystoreKey, GCMParameterSpec(128, iv))
                        }
                        val encryptedKeyBytes = Base64.getDecoder().decode(wrapped.encryptedVaultKeyBase64)
                        val rawVaultKey = cipher.doFinal(encryptedKeyBytes)
                        SecretKeySpec(rawVaultKey, "AES")
                    }.onSuccess { unwrappedKey ->
                        onSuccess(unwrappedKey)
                    }.onFailure {
                        clearBiometricKey()
                        onError("生物识别密钥已失效，请使用主密码解锁后重新开启")
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (isUserCancelError(errorCode)) return
                    onError(errString.toString())
                }
            }
        )

        val (title, subtitle) = when (mode) {
            BiometricAuthMode.FINGERPRINT -> "指纹解锁 CardPocket" to "请验证指纹以解锁卡包"
            BiometricAuthMode.ANY -> "解锁 CardPocket" to "请验证指纹以解锁卡包"
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("取消")
            .setAllowedAuthenticators(authenticatorsFor(mode))
            .build()

        prompt.authenticate(promptInfo)
    }

    private fun authenticatorsFor(mode: BiometricAuthMode): Int = when (mode) {
        BiometricAuthMode.FINGERPRINT -> BiometricManager.Authenticators.BIOMETRIC_STRONG
        BiometricAuthMode.ANY -> ALLOWED_AUTHENTICATORS
    }

    private fun isUserCancelError(errorCode: Int): Boolean =
        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
            errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
            errorCode == BiometricPrompt.ERROR_CANCELED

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
            .setUserAuthenticationRequired(false)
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
        private const val LEGACY_KEY_ALIAS = "cardpocket_biometric_wrap_key_v1"
        private const val KEY_ALIAS = "cardpocket_biometric_wrap_key_v2"
        private const val WRAPPED_KEY_FILE = "biometric_key.enc"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val ALLOWED_AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
    }
}
