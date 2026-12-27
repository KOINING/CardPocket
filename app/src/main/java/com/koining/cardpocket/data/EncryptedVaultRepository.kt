package com.koining.cardpocket.data

import com.koining.cardpocket.security.CryptoEngine
import com.koining.cardpocket.security.EncryptedPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Base64
import javax.crypto.SecretKey

data class UnlockedVault(
    val data: VaultData,
    val key: SecretKey,
    val salt: ByteArray,
    val iterations: Int
)

class EncryptedVaultRepository(
    private val storageDir: File
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val vaultFile: File
        get() = File(storageDir, VAULT_FILE_NAME)

    private val settingsFile: File
        get() = File(storageDir, SETTINGS_FILE_NAME)

    fun hasVault(): Boolean = vaultFile.exists() && vaultFile.length() > 0

    fun loadSettings(): VaultSettings {
        if (!settingsFile.exists()) return VaultSettings()
        return runCatching {
            json.decodeFromString<VaultSettings>(settingsFile.readText(Charsets.UTF_8))
        }.getOrDefault(VaultSettings())
    }

    fun saveSettings(settings: VaultSettings) {
        storageDir.mkdirs()
        atomicWriteText(settingsFile, json.encodeToString(settings))
    }

    fun createVault(
        masterPassword: CharArray,
        initialData: VaultData = VaultData()
    ): UnlockedVault {
        storageDir.mkdirs()
        val salt = CryptoEngine.generateSalt()
        val iterations = CryptoEngine.DEFAULT_ITERATIONS
        val key = CryptoEngine.deriveKey(masterPassword, salt, iterations)
        saveVault(initialData, key, salt, iterations)
        return UnlockedVault(
            data = initialData,
            key = key,
            salt = salt,
            iterations = iterations
        )
    }

    fun unlockVault(masterPassword: CharArray): Result<UnlockedVault> = runCatching {
        require(hasVault()) { "卡包尚未初始化" }
        val payload = json.decodeFromString<EncryptedPayload>(vaultFile.readText(Charsets.UTF_8))
        val salt = Base64.getDecoder().decode(payload.saltBase64)
        val key = CryptoEngine.deriveKey(masterPassword, salt, payload.iterations)
        val plainJson = CryptoEngine.decryptFromPayload(payload, key)
        val data = json.decodeFromString<VaultData>(plainJson)
        UnlockedVault(
            data = data,
            key = key,
            salt = salt,
            iterations = payload.iterations
        )
    }

    fun unlockVaultWithKey(key: SecretKey): Result<UnlockedVault> = runCatching {
        require(hasVault()) { "卡包尚未初始化" }
        val payload = json.decodeFromString<EncryptedPayload>(vaultFile.readText(Charsets.UTF_8))
        val salt = Base64.getDecoder().decode(payload.saltBase64)
        val plainJson = CryptoEngine.decryptFromPayload(payload, key)
        val data = json.decodeFromString<VaultData>(plainJson)
        UnlockedVault(
            data = data,
            key = key,
            salt = salt,
            iterations = payload.iterations
        )
    }

    fun saveVault(
        data: VaultData,
        key: SecretKey,
        salt: ByteArray,
        iterations: Int = CryptoEngine.DEFAULT_ITERATIONS
    ) {
        storageDir.mkdirs()
        val plainJson = json.encodeToString(data)
        val payload = CryptoEngine.encryptToPayload(plainJson, key, salt, iterations)
        atomicWriteText(vaultFile, json.encodeToString(payload))
    }

    fun changeMasterPassword(
        oldPassword: CharArray,
        newPassword: CharArray
    ): Result<UnlockedVault> = runCatching {
        val unlocked = unlockVault(oldPassword).getOrThrow()
        val newSalt = CryptoEngine.generateSalt()
        val newIterations = CryptoEngine.DEFAULT_ITERATIONS
        val newKey = CryptoEngine.deriveKey(newPassword, newSalt, newIterations)
        saveVault(unlocked.data, newKey, newSalt, newIterations)
        UnlockedVault(
            data = unlocked.data,
            key = newKey,
            salt = newSalt,
            iterations = newIterations
        )
    }

    fun exportEncryptedBackup(
        data: VaultData,
        backupPassword: CharArray
    ): String {
        val plainJson = json.encodeToString(data)
        val payload = CryptoEngine.encryptWithPassword(plainJson, backupPassword)
        val envelope = VaultBackupEnvelope(
            exportedAt = System.currentTimeMillis(),
            payload = payload
        )
        return json.encodeToString(envelope)
    }

    fun importEncryptedBackup(
        backupJson: String,
        backupPassword: CharArray
    ): Result<VaultData> = runCatching {
        val envelope = json.decodeFromString<VaultBackupEnvelope>(backupJson)
        require(envelope.app == "CardPocket") { "不是有效的 CardPocket 备份文件" }
        val plainJson = CryptoEngine.decryptWithPassword(envelope.payload, backupPassword)
        json.decodeFromString<VaultData>(plainJson)
    }

    private fun atomicWriteText(target: File, content: String) {
        val tempFile = File(target.parentFile, "${target.name}.tmp")
        tempFile.writeText(content, Charsets.UTF_8)
        try {
            Files.move(
                tempFile.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: java.nio.file.AtomicMoveNotSupportedException) {
            Files.move(
                tempFile.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    companion object {
        private const val VAULT_FILE_NAME = "vault.enc"
        private const val SETTINGS_FILE_NAME = "settings.json"
    }
}
