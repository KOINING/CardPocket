package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EncryptedVaultRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun createUnlockSaveAndReloadVault() {
        val repo = EncryptedVaultRepository(tempFolder.newFolder("vault_test"))
        assertFalse(repo.hasVault())

        val masterPwd = "VaultMaster@2026".toCharArray()
        val initialItems = SampleDataProvider.createSampleItems()
        val created = repo.createVault(masterPwd, VaultData(items = initialItems))
        assertTrue(repo.hasVault())

        val unlocked = repo.unlockVault("VaultMaster@2026".toCharArray()).getOrThrow()
        assertEquals(initialItems.size, unlocked.data.items.size)
        assertEquals(initialItems.first().title, unlocked.data.items.first().title)

        // Wrong password fails
        assertTrue(repo.unlockVault("WrongPassword".toCharArray()).isFailure)

        // Update & persist
        val added = VaultItem(
            type = ItemType.ACCOUNT,
            title = "测试邮箱",
            account = AccountData(username = "tester", password = "Secret#Password1")
        )
        val updatedData = unlocked.data.copy(items = unlocked.data.items + added)
        repo.saveVault(updatedData, created.key, created.salt, created.iterations)

        val reloaded = repo.unlockVault("VaultMaster@2026".toCharArray()).getOrThrow()
        assertEquals(initialItems.size + 1, reloaded.data.items.size)
        assertTrue(reloaded.data.items.any { it.title == "测试邮箱" })
    }

    @Test
    fun changeMasterPasswordReEncryptsVault() {
        val repo = EncryptedVaultRepository(tempFolder.newFolder("vault_rekey"))
        repo.createVault("OldPass#123".toCharArray(), VaultData(items = SampleDataProvider.createSampleItems()))

        val changed = repo.changeMasterPassword(
            oldPassword = "OldPass#123".toCharArray(),
            newPassword = "NewPass#456".toCharArray()
        )
        assertTrue(changed.isSuccess)
        assertTrue(repo.unlockVault("OldPass#123".toCharArray()).isFailure)
        assertTrue(repo.unlockVault("NewPass#456".toCharArray()).isSuccess)
    }

    @Test
    fun encryptedBackupExportAndImportRoundTrip() {
        val repo = EncryptedVaultRepository(tempFolder.newFolder("vault_backup"))
        val originalData = VaultData(items = SampleDataProvider.createSampleItems())
        val backupJson = repo.exportEncryptedBackup(originalData, "BackupSecret#99".toCharArray())

        // Wrong backup password fails
        assertTrue(repo.importEncryptedBackup(backupJson, "WrongSecret".toCharArray()).isFailure)

        // Correct backup password succeeds
        val restored = repo.importEncryptedBackup(backupJson, "BackupSecret#99".toCharArray()).getOrThrow()
        assertEquals(originalData.items.size, restored.items.size)
        assertEquals(originalData.items.map { it.title }, restored.items.map { it.title })
    }
}
