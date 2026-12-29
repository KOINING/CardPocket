package com.koining.cardpocket.ui

import android.app.Application
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.koining.cardpocket.data.EncryptedVaultRepository
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.SampleDataProvider
import com.koining.cardpocket.data.UnlockedVault
import com.koining.cardpocket.data.VaultData
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.data.VaultSettings
import com.koining.cardpocket.security.BiometricKeyManager
import com.koining.cardpocket.security.CardReminder
import com.koining.cardpocket.security.CardReminderAnalyzer
import com.koining.cardpocket.security.ClipboardGuard
import com.koining.cardpocket.security.SecurityAuditAnalyzer
import com.koining.cardpocket.security.SecurityAuditReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class VaultFilter(val label: String) {
    ALL("全部"),
    FAVORITES("收藏"),
    BANK_CARD("银行卡"),
    GOOGLE_ACCOUNT("谷歌账号"),
    ACCOUNT("账号密码"),
    CUSTOM_CARD("证件卡片")
}

sealed interface AppScreen {
    data object Home : AppScreen
    data object TotpHub : AppScreen
    data class Detail(val itemId: String) : AppScreen
    data class Edit(val itemId: String? = null, val defaultType: ItemType = ItemType.BANK_CARD) : AppScreen
    data object Settings : AppScreen
    data object SecurityAudit : AppScreen
    data object Trash : AppScreen
    data object VersionInfo : AppScreen
    data object AppIntro : AppScreen
    data object UnlockHistory : AppScreen
    data object SecurityProtection : AppScreen
    data object AiSettings : AppScreen
    data object ToolsHub : AppScreen
    data object Subscriptions : AppScreen
    data object PrepaidCards : AppScreen
    data object Ledger : AppScreen
    data object StressToy : AppScreen
    data object DailyFortune : AppScreen
}

data class VaultUiState(
    val hasVault: Boolean = false,
    val isUnlocked: Boolean = false,
    val isLoading: Boolean = false,
    val authError: String? = null,
    val items: List<VaultItem> = emptyList(),
    val subscriptions: List<com.koining.cardpocket.data.SubscriptionItem> = emptyList(),
    val prepaidCards: List<com.koining.cardpocket.data.PrepaidCardItem> = emptyList(),
    val ledgerEntries: List<com.koining.cardpocket.data.LedgerEntry> = emptyList(),
    val aiConfig: com.koining.cardpocket.data.AiConfig = com.koining.cardpocket.data.AiConfig(),
    val searchQuery: String = "",
    val activeFilter: VaultFilter = VaultFilter.ALL,
    val currentScreen: AppScreen = AppScreen.Home,
    val backStack: List<AppScreen> = emptyList(),
    val settings: VaultSettings = VaultSettings(),
    val biometricAvailable: Boolean = false,
    val biometricReadyToUnlock: Boolean = false,
    val fingerprintAvailable: Boolean = false,
    val fingerprintReadyToUnlock: Boolean = false,
    val showOnboarding: Boolean = false,
    val dismissedReminderKeys: Set<String> = emptySet()
) {
    val activeItems: List<VaultItem>
        get() = items.filterNot { it.isTrashed }

    val trashedItems: List<VaultItem>
        get() = items.filter { it.isTrashed }.sortedByDescending { it.deletedAt ?: 0L }

    val reminders: List<CardReminder>
        get() {
            val cardReminders = CardReminderAnalyzer.analyze(activeItems)
            val backupReminder = CardReminderAnalyzer.analyzeBackupReminder(activeItems.size, settings)
            return (cardReminders + listOfNotNull(backupReminder))
                .filterNot { it.reminderKey in dismissedReminderKeys }
        }

    val auditReport: SecurityAuditReport
        get() = SecurityAuditAnalyzer.analyze(activeItems)

    val filteredItems: List<VaultItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return activeItems
                .filter { item ->
                    val matchesFilter = when (activeFilter) {
                        VaultFilter.ALL -> true
                        VaultFilter.FAVORITES -> item.isFavorite
                        VaultFilter.BANK_CARD -> item.type == ItemType.BANK_CARD
                        VaultFilter.GOOGLE_ACCOUNT -> item.type == ItemType.GOOGLE_ACCOUNT
                        VaultFilter.ACCOUNT -> item.type == ItemType.ACCOUNT
                        VaultFilter.CUSTOM_CARD -> item.type == ItemType.CUSTOM_CARD
                    }
                    if (!matchesFilter) return@filter false
                    if (q.isEmpty()) return@filter true

                    item.title.lowercase().contains(q) ||
                        item.subtitle.lowercase().contains(q) ||
                        item.notes.lowercase().contains(q) ||
                        item.tags.any { it.lowercase().contains(q) } ||
                        (item.bankCard?.bankName?.lowercase()?.contains(q) == true) ||
                        (item.bankCard?.cardNumber?.contains(q) == true) ||
                        (item.googleAccount?.email?.lowercase()?.contains(q) == true) ||
                        (item.googleAccount?.recoveryEmail?.lowercase()?.contains(q) == true) ||
                        (item.googleAccount?.recoveryPhone?.lowercase()?.contains(q) == true) ||
                        (item.googleAccount?.region?.lowercase()?.contains(q) == true) ||
                        (item.googleAccount?.purpose?.lowercase()?.contains(q) == true) ||
                        (item.account?.serviceName?.lowercase()?.contains(q) == true) ||
                        (item.account?.username?.lowercase()?.contains(q) == true) ||
                        (item.account?.email?.lowercase()?.contains(q) == true) ||
                        (item.customCard?.categoryLabel?.lowercase()?.contains(q) == true) ||
                        (item.customCard?.identifierNumber?.lowercase()?.contains(q) == true)
                }
                .sortedWith(
                    compareByDescending<VaultItem> { it.isFavorite }
                        .thenByDescending { it.updatedAt }
                )
        }
}

class VaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EncryptedVaultRepository(application.filesDir)
    private val attachmentManager = com.koining.cardpocket.security.EncryptedAttachmentManager(application.filesDir)
    private val clipboardGuard = ClipboardGuard(application, viewModelScope)
    private val biometricKeyManager = BiometricKeyManager(application)

    private var unlockedSession: UnlockedVault? = null
    private var autoLockJob: Job? = null

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private fun buildInitialState(): VaultUiState {
        val settings = repository.loadSettings()
        val hasVault = repository.hasVault()
        val hasKey = biometricKeyManager.hasEnrolledKey()
        val bioAvailable = biometricKeyManager.canUseBiometrics()
        val fpAvailable = biometricKeyManager.canUseFingerprint()
        val fpReady = fpAvailable && settings.isFingerprintEnabled && hasKey
        return VaultUiState(
            hasVault = hasVault,
            settings = settings,
            biometricAvailable = bioAvailable,
            biometricReadyToUnlock = fpReady,
            fingerprintAvailable = fpAvailable,
            fingerprintReadyToUnlock = fpReady,
            showOnboarding = !hasVault && !settings.hasCompletedOnboarding
        )
    }

    fun completeOnboarding() {
        val updated = _uiState.value.settings.copy(hasCompletedOnboarding = true)
        _uiState.update { it.copy(showOnboarding = false, settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSettings(updated)
        }
    }

    fun openOnboarding() {
        recordUserActivity()
        _uiState.update { it.copy(showOnboarding = true) }
    }

    fun refreshBiometricStatus() {
        val hasKey = biometricKeyManager.hasEnrolledKey()
        val bioAvailable = biometricKeyManager.canUseBiometrics()
        val fpAvailable = biometricKeyManager.canUseFingerprint()
        _uiState.update { state ->
            val fpReady = fpAvailable && state.settings.isFingerprintEnabled && hasKey
            state.copy(
                biometricAvailable = bioAvailable,
                biometricReadyToUnlock = fpReady,
                fingerprintAvailable = fpAvailable,
                fingerprintReadyToUnlock = fpReady
            )
        }
    }

    fun createMasterVault(password: String, includeSampleData: Boolean) {
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "主密码长度至少需要 6 位") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val initialItems = if (includeSampleData) {
                        SampleDataProvider.createSampleItems()
                    } else {
                        emptyList()
                    }
                    val chars = password.toCharArray()
                    try {
                        repository.createVault(chars, VaultData(items = initialItems))
                    } finally {
                        chars.fill('\u0000')
                    }
                }
            }
            result.onSuccess { session ->
                completeUnlock(session, toast = "加密卡包创建成功")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, authError = err.message ?: "创建卡包失败")
                }
            }
        }
    }

    fun unlockVault(password: String) {
        val currentSettings = _uiState.value.settings
        val cooldownSec = com.koining.cardpocket.security.LockoutGuard.remainingCooldownSeconds(currentSettings)
        if (cooldownSec > 0L) {
            _uiState.update {
                it.copy(authError = com.koining.cardpocket.security.LockoutGuard.formatCooldownText(cooldownSec))
            }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(authError = "请输入主密码") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            val result = withContext(Dispatchers.IO) {
                val chars = password.toCharArray()
                try {
                    repository.unlockVault(chars)
                } finally {
                    chars.fill('\u0000')
                }
            }
            result.onSuccess { session ->
                val resetSettings = appendUnlockLog(
                    com.koining.cardpocket.security.LockoutGuard.resetOnSuccess(_uiState.value.settings),
                    method = "主密码",
                    success = true
                )
                _uiState.update { it.copy(settings = resetSettings) }
                withContext(Dispatchers.IO) { repository.saveSettings(resetSettings) }
                completeUnlock(session, toast = null)
            }.onFailure {
                val updatedSettings = appendUnlockLog(
                    com.koining.cardpocket.security.LockoutGuard.recordFailedAttempt(_uiState.value.settings),
                    method = "主密码",
                    success = false
                )
                withContext(Dispatchers.IO) { repository.saveSettings(updatedSettings) }
                val newCooldown = com.koining.cardpocket.security.LockoutGuard.remainingCooldownSeconds(updatedSettings)
                val msg = if (newCooldown > 0L) {
                    com.koining.cardpocket.security.LockoutGuard.formatCooldownText(newCooldown)
                } else {
                    val left = com.koining.cardpocket.security.LockoutGuard.ATTEMPTS_PER_STAGE -
                        (updatedSettings.failedUnlockAttempts % com.koining.cardpocket.security.LockoutGuard.ATTEMPTS_PER_STAGE)
                    "主密码错误（再输错 $left 次将触发安全冷却锁定）"
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        settings = updatedSettings,
                        authError = msg
                    )
                }
            }
        }
    }

    fun unlockWithBiometric(
        activity: FragmentActivity,
        mode: com.koining.cardpocket.security.BiometricAuthMode = com.koining.cardpocket.security.BiometricAuthMode.ANY
    ) {
        _uiState.update { it.copy(authError = null) }
        biometricKeyManager.authenticateAndUnwrapKey(
            activity = activity,
            mode = mode,
            onSuccess = { unwrappedKey ->
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, authError = null) }
                    val result = withContext(Dispatchers.IO) {
                        repository.unlockVaultWithKey(unwrappedKey)
                    }
                    result.onSuccess { session ->
                        val updatedSettings = appendUnlockLog(
                            com.koining.cardpocket.security.LockoutGuard.resetOnSuccess(_uiState.value.settings),
                            method = "指纹",
                            success = true
                        )
                        _uiState.update { it.copy(settings = updatedSettings) }
                        withContext(Dispatchers.IO) { repository.saveSettings(updatedSettings) }
                        val msg = when (mode) {
                            com.koining.cardpocket.security.BiometricAuthMode.FINGERPRINT -> "指纹解锁成功"
                            com.koining.cardpocket.security.BiometricAuthMode.ANY -> "指纹解锁成功"
                        }
                        completeUnlock(session, toast = msg)
                    }.onFailure {
                        biometricKeyManager.clearBiometricKey()
                        updateSettings { s ->
                            s.copy(
                                biometricEnabled = false,
                                fingerprintEnabled = false,
                                faceUnlockEnabled = false
                            )
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                biometricReadyToUnlock = false,
                                fingerprintReadyToUnlock = false,
                                authError = "生物识别密钥已失效，请使用主密码解锁"
                            )
                        }
                    }
                }
            },
            onError = { errMsg ->
                refreshBiometricStatus()
                _uiState.update { it.copy(authError = errMsg) }
            }
        )
    }

    fun authenticateForSensitiveReveal(
        activity: FragmentActivity,
        fieldLabel: String,
        onVerified: () -> Unit,
        onFallbackPassword: () -> Unit
    ) {
        if (!biometricKeyManager.canUseBiometrics()) {
            onFallbackPassword()
            return
        }
        biometricKeyManager.authenticateForSensitiveView(
            activity = activity,
            title = "验证身份",
            subtitle = "请验证指纹以查看「$fieldLabel」",
            onSuccess = onVerified,
            onUsePassword = onFallbackPassword,
            onError = { msg -> notifyMessage(msg) }
        )
    }

    fun verifyMasterPasswordForReveal(
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        if (password.isEmpty()) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            val verified = withContext(Dispatchers.IO) {
                val chars = password.toCharArray()
                try {
                    repository.unlockVault(chars).isSuccess
                } finally {
                    chars.fill('\u0000')
                }
            }
            onResult(verified)
        }
    }

    fun enableFingerprint(activity: FragmentActivity) {
        recordUserActivity()
        val session = unlockedSession ?: return
        biometricKeyManager.enrollBiometricKey(
            activity = activity,
            vaultKey = session.key,
            mode = com.koining.cardpocket.security.BiometricAuthMode.FINGERPRINT,
            onSuccess = {
                updateSettings {
                    it.copy(
                        biometricEnabled = true,
                        fingerprintEnabled = true,
                        faceUnlockEnabled = false
                    )
                }
                refreshBiometricStatus()
                _messages.tryEmit("已开启指纹解锁")
            },
            onError = { msg -> _messages.tryEmit(msg) }
        )
    }

    fun disableFingerprint() {
        recordUserActivity()
        biometricKeyManager.clearBiometricKey()
        updateSettings {
            it.copy(
                fingerprintEnabled = false,
                faceUnlockEnabled = false,
                biometricEnabled = false
            )
        }
        refreshBiometricStatus()
        _messages.tryEmit("已关闭指纹解锁")
    }

    fun enableBiometric(activity: FragmentActivity) = enableFingerprint(activity)

    fun disableBiometric() {
        recordUserActivity()
        biometricKeyManager.clearBiometricKey()
        updateSettings {
            it.copy(
                biometricEnabled = false,
                fingerprintEnabled = false,
                faceUnlockEnabled = false
            )
        }
        refreshBiometricStatus()
        _messages.tryEmit("已关闭生物识别解锁")
    }

    private suspend fun completeUnlock(session: UnlockedVault, toast: String?) {
        // Automatically purge trashed items older than 30 days
        val cutoff = System.currentTimeMillis() - TRASH_RETENTION_MS
        val purgedItems = session.data.items.filterNot { item ->
            val del = item.deletedAt
            del != null && del < cutoff
        }
        val finalSession = if (purgedItems.size != session.data.items.size) {
            val cleanedData = session.data.copy(items = purgedItems)
            withContext(Dispatchers.IO) {
                repository.saveVault(cleanedData, session.key, session.salt, session.iterations)
            }
            session.copy(data = cleanedData)
        } else {
            session
        }

        unlockedSession = finalSession
        _uiState.update {
            it.copy(
                hasVault = true,
                isUnlocked = true,
                isLoading = false,
                authError = null,
                items = finalSession.data.items,
                subscriptions = finalSession.data.subscriptions,
                prepaidCards = finalSession.data.prepaidCards,
                ledgerEntries = finalSession.data.ledgerEntries,
                aiConfig = finalSession.data.aiConfig,
                currentScreen = AppScreen.Home
            )
        }
        refreshBiometricStatus()
        resetAutoLockTimer()
        if (toast != null) {
            _messages.tryEmit(toast)
        }
    }

    fun lockVault(reason: String? = null) {
        autoLockJob?.cancel()
        autoLockJob = null
        unlockedSession = null
        clipboardGuard.clearNow()
        _uiState.update {
            it.copy(
                isUnlocked = false,
                items = emptyList(),
                subscriptions = emptyList(),
                prepaidCards = emptyList(),
                ledgerEntries = emptyList(),
                aiConfig = com.koining.cardpocket.data.AiConfig(),
                searchQuery = "",
                authError = null,
                currentScreen = AppScreen.Home
            )
        }
        refreshBiometricStatus()
        if (reason != null) {
            _messages.tryEmit(reason)
        }
    }

    fun onAppBackgrounded() {
        val state = _uiState.value
        if (state.isUnlocked && state.settings.lockOnBackground) {
            lockVault()
        }
    }

    fun recordUserActivity() {
        if (_uiState.value.isUnlocked) {
            resetAutoLockTimer()
        }
    }

    private fun resetAutoLockTimer() {
        autoLockJob?.cancel()
        val minutes = _uiState.value.settings.autoLockMinutes
        if (minutes <= 0) return
        autoLockJob = viewModelScope.launch {
            delay(minutes * 60_000L)
            lockVault("超时未操作，卡包已自动锁定")
        }
    }

    fun updateSearchQuery(query: String) {
        recordUserActivity()
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: VaultFilter) {
        recordUserActivity()
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun dismissReminder(reminderKey: String) {
        recordUserActivity()
        _uiState.update { it.copy(dismissedReminderKeys = it.dismissedReminderKeys + reminderKey) }
    }

    fun navigateTo(screen: AppScreen, clearStack: Boolean = false) {
        recordUserActivity()
        _uiState.update { state ->
            if (clearStack) {
                state.copy(currentScreen = screen, backStack = emptyList())
            } else if (state.currentScreen == screen) {
                state
            } else {
                state.copy(
                    currentScreen = screen,
                    backStack = state.backStack + state.currentScreen
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        recordUserActivity()
        val state = _uiState.value
        return when {
            state.backStack.isNotEmpty() -> {
                val previous = state.backStack.last()
                _uiState.update {
                    it.copy(
                        currentScreen = previous,
                        backStack = it.backStack.dropLast(1)
                    )
                }
                true
            }
            state.currentScreen != AppScreen.Home -> {
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.Home,
                        backStack = emptyList()
                    )
                }
                true
            }
            else -> false
        }
    }

    fun saveItem(item: VaultItem) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val now = System.currentTimeMillis()
        val updatedItem = item.copy(updatedAt = now, deletedAt = null)
        val currentList = _uiState.value.items.toMutableList()
        val existingIdx = currentList.indexOfFirst { it.id == updatedItem.id }
        if (existingIdx >= 0) {
            currentList[existingIdx] = updatedItem
        } else {
            currentList.add(0, updatedItem)
        }
        val state = _uiState.value
        // Replace Edit screen with Detail(id) without duplicating Detail(id) on the stack
        val nextStack = if (state.backStack.lastOrNull() == AppScreen.Detail(updatedItem.id)) {
            state.backStack.dropLast(1)
        } else {
            state.backStack
        }
        persistItems(
            session = session,
            newItems = currentList,
            targetScreen = AppScreen.Detail(updatedItem.id),
            targetBackStack = nextStack,
            toast = "已加密保存"
        )
    }

    fun toggleFavorite(itemId: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updatedList = _uiState.value.items.map {
            if (it.id == itemId) it.copy(isFavorite = !it.isFavorite, updatedAt = System.currentTimeMillis()) else it
        }
        persistItems(session, updatedList, targetScreen = null, toast = null)
    }

    fun moveToTrash(itemId: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val now = System.currentTimeMillis()
        val updatedList = _uiState.value.items.map {
            if (it.id == itemId) {
                it.copy(deletedAt = now, isFavorite = false, updatedAt = now)
            } else {
                it
            }
        }
        val state = _uiState.value
        val cleanedStack = state.backStack.filterNot { it == AppScreen.Detail(itemId) }
        val destination = cleanedStack.lastOrNull() ?: AppScreen.Home
        val remainingStack = if (cleanedStack.isNotEmpty()) cleanedStack.dropLast(1) else emptyList()
        persistItems(
            session = session,
            newItems = updatedList,
            targetScreen = destination,
            targetBackStack = remainingStack,
            toast = "已移入回收站（30 天内可恢复）"
        )
    }

    fun restoreFromTrash(itemId: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updatedList = _uiState.value.items.map {
            if (it.id == itemId) it.copy(deletedAt = null, updatedAt = System.currentTimeMillis()) else it
        }
        persistItems(session, updatedList, targetScreen = null, toast = "已恢复卡片")
    }

    fun permanentlyDelete(itemId: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val target = _uiState.value.items.find { it.id == itemId }
        val updatedList = _uiState.value.items.filterNot { it.id == itemId }
        viewModelScope.launch(Dispatchers.IO) {
            target?.attachments?.forEach { attachmentManager.deleteAttachment(it.id) }
        }
        persistItems(session, updatedList, targetScreen = null, toast = "已彻底删除")
    }

    fun emptyTrash() {
        recordUserActivity()
        val session = unlockedSession ?: return
        val trashed = _uiState.value.items.filter { it.isTrashed }
        val updatedList = _uiState.value.items.filterNot { it.isTrashed }
        viewModelScope.launch(Dispatchers.IO) {
            trashed.forEach { item ->
                item.attachments.forEach { attachmentManager.deleteAttachment(it.id) }
            }
        }
        persistItems(session, updatedList, targetScreen = null, toast = "已清空回收站")
    }

    fun loadSampleItems() {
        recordUserActivity()
        val session = unlockedSession ?: return
        val merged = SampleDataProvider.createSampleItems() + _uiState.value.items
        persistItems(session, merged, targetScreen = AppScreen.Home, targetBackStack = emptyList(), toast = "已加载示例卡片")
    }

    private fun persistItems(
        session: UnlockedVault,
        newItems: List<VaultItem>,
        targetScreen: AppScreen?,
        toast: String?,
        targetBackStack: List<AppScreen>? = null,
        countAsBackupChange: Boolean = true
    ) {
        viewModelScope.launch {
            val newData = session.data.copy(items = newItems)
            val updatedSettings = if (countAsBackupChange) {
                _uiState.value.settings.copy(
                    changesSinceLastBackup = _uiState.value.settings.changesSinceLastBackup + 1
                )
            } else {
                _uiState.value.settings
            }
            withContext(Dispatchers.IO) {
                repository.saveVault(newData, session.key, session.salt, session.iterations)
                if (countAsBackupChange) {
                    repository.saveSettings(updatedSettings)
                }
            }
            unlockedSession = session.copy(data = newData)
            _uiState.update { state ->
                state.copy(
                    items = newItems,
                    settings = updatedSettings,
                    currentScreen = targetScreen ?: state.currentScreen,
                    backStack = targetBackStack ?: state.backStack
                )
            }
            if (toast != null) {
                _messages.tryEmit(toast)
            }
        }
    }

    fun saveSubscription(item: com.koining.cardpocket.data.SubscriptionItem) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val current = _uiState.value.subscriptions
        val updated = if (current.any { it.id == item.id }) {
            current.map { if (it.id == item.id) item.copy(updatedAt = System.currentTimeMillis()) else it }
        } else {
            listOf(item.copy(updatedAt = System.currentTimeMillis())) + current
        }
        persistToolsData(session, subscriptions = updated, toast = "已保存订阅")
    }

    fun deleteSubscription(id: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.subscriptions.filterNot { it.id == id }
        persistToolsData(session, subscriptions = updated, toast = "已删除订阅")
    }

    fun renewSubscription(id: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.subscriptions.map { sub ->
            if (sub.id == id) {
                sub.copy(
                    nextBillingDate = com.koining.cardpocket.security.ToolsCalculator.advanceBillingDate(
                        sub.nextBillingDate,
                        sub.cycle
                    ),
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                sub
            }
        }
        persistToolsData(session, subscriptions = updated, toast = "已顺延至下一计费周期")
    }

    fun savePrepaidCard(item: com.koining.cardpocket.data.PrepaidCardItem) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val current = _uiState.value.prepaidCards
        val updated = if (current.any { it.id == item.id }) {
            current.map { if (it.id == item.id) item.copy(updatedAt = System.currentTimeMillis()) else it }
        } else {
            listOf(item.copy(updatedAt = System.currentTimeMillis())) + current
        }
        persistToolsData(session, prepaidCards = updated, toast = "已保存储值/次卡")
    }

    fun deletePrepaidCard(id: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.prepaidCards.filterNot { it.id == id }
        persistToolsData(session, prepaidCards = updated, toast = "已删除储值/次卡")
    }

    fun adjustPrepaidCardBalance(id: String, delta: Double, note: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.prepaidCards.map { card ->
            if (card.id == id) {
                val newBalance = (card.balance + delta).coerceAtLeast(0.0)
                val newInitial = if (delta > 0 && newBalance > card.initialBalance) {
                    newBalance
                } else {
                    card.initialBalance.coerceAtLeast(newBalance)
                }
                val record = com.koining.cardpocket.data.PrepaidCardRecord(
                    delta = delta,
                    note = note.trim()
                )
                card.copy(
                    balance = newBalance,
                    initialBalance = newInitial,
                    records = (listOf(record) + card.records).take(30),
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                card
            }
        }
        val msg = if (delta < 0) "已记录消费" else "已记录充值"
        persistToolsData(session, prepaidCards = updated, toast = msg)
    }

    fun saveLedgerEntry(entry: com.koining.cardpocket.data.LedgerEntry) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val current = _uiState.value.ledgerEntries
        val updated = if (current.any { it.id == entry.id }) {
            current.map { if (it.id == entry.id) entry else it }
        } else {
            listOf(entry) + current
        }
        persistToolsData(session, ledgerEntries = updated, toast = "已记一笔")
    }

    fun deleteLedgerEntry(id: String) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.ledgerEntries.filterNot { it.id == id }
        persistToolsData(session, ledgerEntries = updated, toast = "已删除账目")
    }

    fun saveAiConfig(config: com.koining.cardpocket.data.AiConfig) {
        recordUserActivity()
        val session = unlockedSession ?: return
        persistToolsData(session, aiConfig = config, toast = "已保存 AI 配置")
    }

    fun setAiEnabled(enabled: Boolean) {
        recordUserActivity()
        val session = unlockedSession ?: return
        val updated = _uiState.value.aiConfig.copy(enabled = enabled)
        persistToolsData(
            session = session,
            aiConfig = updated,
            toast = if (enabled) "已启用 AI 服务" else "已关闭 AI 服务"
        )
    }

    private fun persistToolsData(
        session: UnlockedVault,
        subscriptions: List<com.koining.cardpocket.data.SubscriptionItem> = _uiState.value.subscriptions,
        prepaidCards: List<com.koining.cardpocket.data.PrepaidCardItem> = _uiState.value.prepaidCards,
        ledgerEntries: List<com.koining.cardpocket.data.LedgerEntry> = _uiState.value.ledgerEntries,
        aiConfig: com.koining.cardpocket.data.AiConfig = _uiState.value.aiConfig,
        toast: String? = null
    ) {
        viewModelScope.launch {
            val newData = session.data.copy(
                subscriptions = subscriptions,
                prepaidCards = prepaidCards,
                ledgerEntries = ledgerEntries,
                aiConfig = aiConfig
            )
            val updatedSettings = _uiState.value.settings.copy(
                changesSinceLastBackup = _uiState.value.settings.changesSinceLastBackup + 1
            )
            withContext(Dispatchers.IO) {
                repository.saveVault(newData, session.key, session.salt, session.iterations)
                repository.saveSettings(updatedSettings)
            }
            unlockedSession = session.copy(data = newData)
            _uiState.update { state ->
                state.copy(
                    subscriptions = subscriptions,
                    prepaidCards = prepaidCards,
                    ledgerEntries = ledgerEntries,
                    aiConfig = aiConfig,
                    settings = updatedSettings
                )
            }
            if (toast != null) {
                _messages.tryEmit(toast)
            }
        }
    }

    fun markBackupExported() {
        recordUserActivity()
        val now = System.currentTimeMillis()
        updateSettings {
            it.copy(
                lastBackupAt = now,
                changesSinceLastBackup = 0
            )
        }
        _uiState.update { state ->
            state.copy(
                dismissedReminderKeys = state.dismissedReminderKeys.filterNot {
                    it.startsWith(CardReminderAnalyzer.BACKUP_REMINDER_TARGET_ID)
                }.toSet()
            )
        }
    }

    fun saveEncryptedAttachment(
        bitmap: android.graphics.Bitmap,
        label: String,
        onSaved: (com.koining.cardpocket.data.AttachmentMeta) -> Unit
    ) {
        recordUserActivity()
        val session = unlockedSession ?: return
        viewModelScope.launch {
            val meta = withContext(Dispatchers.IO) {
                val jpegBytes = attachmentManager.compressBitmapToJpeg(bitmap)
                val id = attachmentManager.saveEncryptedBytes(jpegBytes, session.key)
                com.koining.cardpocket.data.AttachmentMeta(
                    id = id,
                    label = label.ifBlank { "加密证件照" }
                )
            }
            onSaved(meta)
            _messages.tryEmit("照片已加密保存到本地")
        }
    }

    fun loadDecryptedAttachment(
        attachmentId: String,
        onLoaded: (android.graphics.Bitmap?) -> Unit
    ) {
        val session = unlockedSession
        if (session == null) {
            onLoaded(null)
            return
        }
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                attachmentManager.loadDecryptedBytes(attachmentId, session.key)
                    .getOrNull()
                    ?.let { attachmentManager.decodeBitmap(it) }
            }
            onLoaded(bmp)
        }
    }

    fun deleteAttachmentFile(attachmentId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            attachmentManager.deleteAttachment(attachmentId)
        }
    }

    fun copySensitive(label: String, value: String) {
        recordUserActivity()
        if (value.isBlank()) return
        val seconds = _uiState.value.settings.clipboardAutoClearSeconds
        clipboardGuard.copySensitive(label, value, delayMs = seconds * 1000L)
        val msg = if (seconds > 0) {
            "已复制，${seconds} 秒后自动清空剪贴板"
        } else {
            "已复制"
        }
        _messages.tryEmit(msg)
    }

    private fun appendUnlockLog(
        settings: VaultSettings,
        method: String,
        success: Boolean
    ): VaultSettings {
        val entry = com.koining.cardpocket.data.UnlockLogEntry(
            timestampMillis = System.currentTimeMillis(),
            method = method,
            success = success
        )
        val updated = (listOf(entry) + settings.unlockHistory).take(20)
        return settings.copy(unlockHistory = updated)
    }

    fun updateSettings(transform: (VaultSettings) -> VaultSettings) {
        recordUserActivity()
        val updated = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSettings(updated)
        }
        resetAutoLockTimer()
    }

    fun changeMasterPassword(
        oldPassword: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        recordUserActivity()
        if (newPassword.length < 6) {
            onResult(false, "新主密码长度至少需要 6 位")
            return
        }
        val oldKey = unlockedSession?.key
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val oldChars = oldPassword.toCharArray()
                val newChars = newPassword.toCharArray()
                try {
                    repository.changeMasterPassword(oldChars, newChars)
                } finally {
                    oldChars.fill('\u0000')
                    newChars.fill('\u0000')
                }
            }
            result.onSuccess { newSession ->
                if (oldKey != null) {
                    withContext(Dispatchers.IO) {
                        attachmentManager.reEncryptAll(oldKey, newSession.key)
                    }
                }
                unlockedSession = newSession
                if (_uiState.value.settings.hasAnyBiometricEnabled) {
                    biometricKeyManager.clearBiometricKey()
                    updateSettings {
                        it.copy(
                            biometricEnabled = false,
                            fingerprintEnabled = false,
                            faceUnlockEnabled = false
                        )
                    }
                    refreshBiometricStatus()
                }
                onResult(true, "主密码已更新并重新加密卡包（若已开启生物识别请重新开启）")
                _messages.tryEmit("主密码已更新")
            }.onFailure {
                onResult(false, "原主密码不正确")
            }
        }
    }

    fun buildEncryptedBackup(
        backupPassword: String,
        onResult: (Result<String>) -> Unit
    ) {
        recordUserActivity()
        val session = unlockedSession
        if (session == null) {
            onResult(Result.failure(IllegalStateException("卡包未解锁")))
            return
        }
        if (backupPassword.length < 6) {
            onResult(Result.failure(IllegalArgumentException("备份密码长度至少需要 6 位")))
            return
        }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val chars = backupPassword.toCharArray()
                    try {
                        repository.exportEncryptedBackup(session.data, chars)
                    } finally {
                        chars.fill('\u0000')
                    }
                }
            }
            onResult(res)
        }
    }

    fun importEncryptedBackup(
        backupJson: String,
        backupPassword: String,
        replaceExisting: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        recordUserActivity()
        val session = unlockedSession ?: return
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                val chars = backupPassword.toCharArray()
                try {
                    repository.importEncryptedBackup(backupJson, chars)
                } finally {
                    chars.fill('\u0000')
                }
            }
            res.onSuccess { importedData ->
                val mergedItems = if (replaceExisting) {
                    importedData.items
                } else {
                    val existingIds = _uiState.value.items.map { it.id }.toSet()
                    val newOnes = importedData.items.filterNot { it.id in existingIds }
                    newOnes + _uiState.value.items
                }
                persistItems(
                    session = session,
                    newItems = mergedItems,
                    targetScreen = null,
                    toast = "成功导入 ${importedData.items.size} 条记录"
                )
                onResult(true, "导入成功（共 ${importedData.items.size} 条记录）")
            }.onFailure {
                onResult(false, "解密失败：备份密码错误或文件已损坏")
            }
        }
    }

    fun notifyMessage(message: String) {
        _messages.tryEmit(message)
    }

    companion object {
        const val TRASH_RETENTION_DAYS = 30
        const val TRASH_RETENTION_MS = TRASH_RETENTION_DAYS * 24L * 60L * 60L * 1000L
    }
}
