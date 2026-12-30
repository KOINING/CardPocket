package com.koining.cardpocket

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.ui.AppScreen
import com.koining.cardpocket.ui.VaultUiState
import com.koining.cardpocket.ui.VaultViewModel
import com.koining.cardpocket.ui.components.FloatingIslandNavBar
import com.koining.cardpocket.ui.components.MainTab
import com.koining.cardpocket.ui.screens.EditItemScreen
import com.koining.cardpocket.ui.screens.ItemDetailScreen
import com.koining.cardpocket.ui.screens.LockScreen
import com.koining.cardpocket.ui.screens.SecurityAuditScreen
import com.koining.cardpocket.ui.screens.SettingsScreen
import com.koining.cardpocket.ui.screens.TotpHubScreen
import com.koining.cardpocket.ui.screens.TrashScreen
import com.koining.cardpocket.ui.screens.VaultHomeScreen
import com.koining.cardpocket.ui.theme.CardPocketTheme

class MainActivity : FragmentActivity() {

    private val viewModel: VaultViewModel by viewModels()
    private val pendingOpenFocusTimer = androidx.compose.runtime.mutableStateOf(false)

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleFocusTimerIntent(intent)
    }

    private fun handleFocusTimerIntent(intent: android.content.Intent?) {
        if (intent?.action == "com.koining.cardpocket.ACTION_PIN_FOCUS_WIDGET") {
            intent.action = null
            requestPinFocusWidget()
            return
        }
        if (intent?.getBooleanExtra(
                com.koining.cardpocket.security.FocusLiveUpdateHelper.EXTRA_OPEN_FOCUS_TIMER,
                false
            ) == true
        ) {
            intent.removeExtra(com.koining.cardpocket.security.FocusLiveUpdateHelper.EXTRA_OPEN_FOCUS_TIMER)
            if (viewModel.uiState.value.isUnlocked) {
                viewModel.navigateTo(AppScreen.FocusTimer)
            } else {
                pendingOpenFocusTimer.value = true
            }
        }
    }

    private fun requestPinFocusWidget() {
        val manager = android.appwidget.AppWidgetManager.getInstance(this)
        val provider = android.content.ComponentName(
            this,
            com.koining.cardpocket.widget.FocusClockWidgetProvider::class.java
        )
        if (manager.isRequestPinAppWidgetSupported) {
            val ok = runCatching {
                manager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
            if (!ok) {
                viewModel.notifyMessage("请在桌面长按空白处进入小组件添加「专注时钟」")
            }
        } else {
            viewModel.notifyMessage("当前桌面不支持一键添加，请在桌面组件库搜索「专注时钟」")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val crashPrefs = getSharedPreferences("cardpocket_crash_prefs", MODE_PRIVATE)
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                val trace = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) [${t.name}]\n" +
                    e.stackTraceToString().take(6000)
                crashPrefs.edit().putString("last_crash", trace).commit()
            }
            prevHandler?.uncaughtException(t, e)
        }
        com.koining.cardpocket.ui.components.ActiveVaultSessionBridge.attach(viewModel)
        handleFocusTimerIntent(intent)

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_STOP -> {
                        if (!com.koining.cardpocket.ui.components.ActiveVaultSessionBridge.isInternalNavigation) {
                            viewModel.onAppBackgrounded()
                        }
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        com.koining.cardpocket.ui.components.ActiveVaultSessionBridge.isInternalNavigation = false
                        viewModel.refreshBiometricStatus()
                    }
                    else -> Unit
                }
            }
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            var pendingCrashLog by remember { mutableStateOf(crashPrefs.getString("last_crash", null)) }

            LaunchedEffect(uiState.isUnlocked, pendingOpenFocusTimer.value) {
                if (uiState.isUnlocked && pendingOpenFocusTimer.value) {
                    pendingOpenFocusTimer.value = false
                    viewModel.navigateTo(AppScreen.FocusTimer)
                }
            }

            LaunchedEffect(uiState.settings.preventScreenshots) {
                if (uiState.settings.preventScreenshots) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            CardPocketTheme(themeMode = uiState.settings.themeMode) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.koining.cardpocket.ui.components.LocalLuminousEffectEnabled provides uiState.settings.luminousEffectEnabled
                ) {
                    CardPocketAppRoot(
                        activity = this@MainActivity,
                        viewModel = viewModel
                    )
                    pendingCrashLog?.let { logText ->
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = {
                                crashPrefs.edit().remove("last_crash").apply()
                                pendingCrashLog = null
                            },
                            title = { Text("检测到上次闪退日志") },
                            text = {
                                androidx.compose.foundation.lazy.LazyColumn(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    item {
                                        Text(
                                            text = logText,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                androidx.compose.material3.TextButton(
                                    onClick = {
                                        val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        cm.setPrimaryClip(android.content.ClipData.newPlainText("crash_log", logText))
                                        crashPrefs.edit().remove("last_crash").apply()
                                        pendingCrashLog = null
                                    }
                                ) { Text("复制并关闭") }
                            },
                            dismissButton = {
                                androidx.compose.material3.TextButton(
                                    onClick = {
                                        crashPrefs.edit().remove("last_crash").apply()
                                        pendingCrashLog = null
                                    }
                                ) { Text("忽略") }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        viewModel.recordUserActivity()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardPocketAppRoot(
    activity: FragmentActivity,
    viewModel: VaultViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && uiState.isUnlocked) {
            val alerts = com.koining.cardpocket.security.ExpiryNotificationHelper.findUpcomingExpiryAlerts(
                subscriptions = uiState.subscriptions,
                prepaidCards = uiState.prepaidCards,
                items = uiState.activeItems
            )
            com.koining.cardpocket.security.ExpiryNotificationHelper.notifyIfNeeded(context, alerts)
        }
    }

    LaunchedEffect(uiState.isUnlocked, uiState.subscriptions.size, uiState.prepaidCards.size, uiState.activeItems.size) {
        if (!uiState.isUnlocked) return@LaunchedEffect
        val alerts = com.koining.cardpocket.security.ExpiryNotificationHelper.findUpcomingExpiryAlerts(
            subscriptions = uiState.subscriptions,
            prepaidCards = uiState.prepaidCards,
            items = uiState.activeItems
        )
        if (alerts.isEmpty()) return@LaunchedEffect
        if (com.koining.cardpocket.security.ExpiryNotificationHelper.hasNotificationPermission(context)) {
            com.koining.cardpocket.security.ExpiryNotificationHelper.notifyIfNeeded(context, alerts)
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val prefs = context.getSharedPreferences("cardpocket_expiry_notify_prefs", android.content.Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notification_prompted", false)) {
                prefs.edit().putBoolean("notification_prompted", true).apply()
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    BackHandler(enabled = uiState.isUnlocked && uiState.currentScreen != AppScreen.Home) {
        viewModel.navigateBack()
    }

    val activeMainTab: MainTab? = if (!uiState.isUnlocked || uiState.showOnboarding) {
        null
    } else {
        when (uiState.currentScreen) {
            AppScreen.Home -> MainTab.VAULT
            AppScreen.TotpHub -> MainTab.TOTP
            AppScreen.ToolsHub -> MainTab.TOOLS
            AppScreen.Settings -> MainTab.SETTINGS
            else -> null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.showOnboarding) {
            com.koining.cardpocket.ui.screens.OnboardingScreen(
                isReplay = uiState.isUnlocked,
                onFinish = viewModel::completeOnboarding
            )
        } else if (!uiState.isUnlocked) {
            LockScreen(
                hasVault = uiState.hasVault,
                isLoading = uiState.isLoading,
                authError = uiState.authError,
                biometricReadyToUnlock = uiState.biometricReadyToUnlock,
                fingerprintReadyToUnlock = uiState.fingerprintReadyToUnlock,
                lockoutUntilMillis = uiState.settings.lockoutUntilMillis,
                onCreateVault = { pwd, includeSample ->
                    viewModel.createMasterVault(pwd, includeSample)
                },
                onUnlockVault = { pwd ->
                    viewModel.unlockVault(pwd)
                },
                onBiometricUnlock = {
                    viewModel.unlockWithBiometric(activity)
                },
                onFingerprintUnlock = {
                    viewModel.unlockWithBiometric(
                        activity,
                        com.koining.cardpocket.security.BiometricAuthMode.FINGERPRINT
                    )
                }
            )
        } else {
            AnimatedContent(
                targetState = uiState.currentScreen,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(280)) + scaleIn(initialScale = 0.975f, animationSpec = tween(300)))
                        .togetherWith(fadeOut(animationSpec = tween(200)))
                },
                modifier = Modifier.fillMaxSize(),
                label = "fluid_screen_transition"
            ) { screen ->
                RenderAppScreen(
                    screen = screen,
                    activity = activity,
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }

        // Standalone Floating '+' Island above bottom-right of nav bar (only on Vault / TOTP tabs)
        AnimatedVisibility(
            visible = activeMainTab == MainTab.VAULT || activeMainTab == MainTab.TOTP,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 24.dp, bottom = 92.dp)
        ) {
            com.koining.cardpocket.ui.components.FloatingAddIslandButton(
                onClick = { showAddSheet = true }
            )
        }

        // ColorOS 17 Floating Liquid-Glass Bottom Navigation Bar (pure centered 4-tab capsule)
        AnimatedVisibility(
            visible = activeMainTab != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (activeMainTab != null) {
                FloatingIslandNavBar(
                    selectedTab = activeMainTab,
                    hasAuditWarning = uiState.auditReport.score < 75,
                    onSelectTab = { tab ->
                        val target = when (tab) {
                            MainTab.VAULT -> AppScreen.Home
                            MainTab.TOTP -> AppScreen.TotpHub
                            MainTab.TOOLS -> AppScreen.ToolsHub
                            MainTab.SETTINGS -> AppScreen.Settings
                        }
                        viewModel.navigateTo(target, clearStack = true)
                    }
                )
            }
        }

        com.koining.cardpocket.ui.components.LuminousToastHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (activeMainTab != null) 92.dp else 18.dp)
        )
    }

    if (showAddSheet) {
        val addSheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = addSheetState,
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            dragHandle = null
        ) {
            com.koining.cardpocket.ui.components.FloatingSheetContainer(
                title = "添加新卡片"
            ) {
                com.koining.cardpocket.ui.components.LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text("银行卡", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("支持离线 BIN 识别、拍照 OCR 与渐变卡面") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.CreditCard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            colors = androidx.compose.material3.ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.clickable {
                                showAddSheet = false
                                viewModel.navigateTo(AppScreen.Edit(null, ItemType.BANK_CARD))
                            }
                        )
                        com.koining.cardpocket.ui.components.LuminousDivider()
                        ListItem(
                            headlineContent = { Text("谷歌账号", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("专属保存 Gmail、密码、地区/用途、辅助邮箱、2FA 与 8 位备用码") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = androidx.compose.ui.graphics.Color(0xFF4285F4)
                                )
                            },
                            colors = androidx.compose.material3.ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.clickable {
                                showAddSheet = false
                                viewModel.navigateTo(AppScreen.Edit(null, ItemType.GOOGLE_ACCOUNT))
                            }
                        )
                        com.koining.cardpocket.ui.components.LuminousDivider()
                        ListItem(
                            headlineContent = { Text("账号与密码", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("保存网站/应用登录信息，支持 TOTP 动态码与强密码生成") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            },
                            colors = androidx.compose.material3.ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.clickable {
                                showAddSheet = false
                                viewModel.navigateTo(AppScreen.Edit(null, ItemType.ACCOUNT))
                            }
                        )
                        com.koining.cardpocket.ui.components.LuminousDivider()
                        ListItem(
                            headlineContent = { Text("证件与自定义卡片", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("身份证、会员卡、Wi-Fi、安全笔记，支持加密证件照与水印分享") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            },
                            colors = androidx.compose.material3.ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.clickable {
                                showAddSheet = false
                                viewModel.navigateTo(AppScreen.Edit(null, ItemType.CUSTOM_CARD))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderAppScreen(
    screen: AppScreen,
    activity: FragmentActivity,
    viewModel: VaultViewModel,
    uiState: VaultUiState
) {
    when (screen) {
        AppScreen.Home -> {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val bankCardRadiusPx = with(density) { 24.dp.toPx() }
            val listCardRadiusPx = with(density) { 22.dp.toPx() }
            VaultHomeScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectFilter = viewModel::selectFilter,
                onOpenItem = { id -> viewModel.navigateTo(AppScreen.Detail(id)) },
                onOpenBankCardWithOrigin = { id, bounds, bmp ->
                    com.koining.cardpocket.ui.components.SharedViewKitBridge.launchItemDetail(
                        activity = activity,
                        itemId = id,
                        originBounds = bounds,
                        radiusPx = bankCardRadiusPx,
                        snapshotBitmap = bmp,
                        onFallback = { viewModel.navigateTo(AppScreen.Detail(id)) }
                    )
                },
                onOpenCardWithOrigin = { id, bounds, bmp ->
                    com.koining.cardpocket.ui.components.SharedViewKitBridge.launchItemDetail(
                        activity = activity,
                        itemId = id,
                        originBounds = bounds,
                        radiusPx = listCardRadiusPx,
                        snapshotBitmap = bmp,
                        onFallback = { viewModel.navigateTo(AppScreen.Detail(id)) }
                    )
                },
                onAddItem = { type -> viewModel.navigateTo(AppScreen.Edit(null, type)) },
                onToggleFavorite = viewModel::toggleFavorite,
                onCopySensitive = viewModel::copySensitive,
                onDismissReminder = viewModel::dismissReminder,
                onOpenSecurityAudit = { viewModel.navigateTo(AppScreen.SecurityAudit) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                onLockNow = { viewModel.lockVault("卡包已锁定") },
                onLoadSamples = viewModel::loadSampleItems
            )
        }

        AppScreen.TotpHub -> {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val totpRadiusPx = with(density) { 22.dp.toPx() }
            TotpHubScreen(
                items = uiState.activeItems,
                onOpenItem = { id -> viewModel.navigateTo(AppScreen.Detail(id)) },
                onOpenItemWithOrigin = { id, bounds, bmp ->
                    com.koining.cardpocket.ui.components.SharedViewKitBridge.launchItemDetail(
                        activity = activity,
                        itemId = id,
                        originBounds = bounds,
                        radiusPx = totpRadiusPx,
                        snapshotBitmap = bmp,
                        onFallback = { viewModel.navigateTo(AppScreen.Detail(id)) }
                    )
                },
                onAddAccount = { viewModel.navigateTo(AppScreen.Edit(null, ItemType.ACCOUNT)) },
                onCopyCode = viewModel::copySensitive
            )
        }

        is AppScreen.Detail -> {
            val item = uiState.activeItems.find { it.id == screen.itemId }
            if (item == null) {
                LaunchedEffect(screen.itemId) {
                    viewModel.navigateBack()
                }
            } else {
                ItemDetailScreen(
                    item = item,
                    onBack = { viewModel.navigateBack() },
                    onEdit = {
                        viewModel.navigateTo(AppScreen.Edit(item.id, item.type))
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                    onDelete = { viewModel.moveToTrash(item.id) },
                    onCopySensitive = viewModel::copySensitive,
                    onLoadAttachment = viewModel::loadDecryptedAttachment,
                    onNotify = viewModel::notifyMessage,
                    fingerprintUnlockEnabled = uiState.fingerprintReadyToUnlock ||
                        (uiState.settings.fingerprintEnabled && uiState.fingerprintAvailable),
                    onRequestBiometricReveal = { label, onVerified, onFallback ->
                        viewModel.authenticateForSensitiveReveal(
                            activity = activity,
                            fieldLabel = label,
                            onVerified = onVerified,
                            onFallbackPassword = onFallback
                        )
                    },
                    onVerifyMasterPassword = viewModel::verifyMasterPasswordForReveal
                )
            }
        }

        is AppScreen.Edit -> {
            val existing = screen.itemId?.let { id ->
                uiState.activeItems.find { it.id == id }
            }
            EditItemScreen(
                existingItem = existing,
                defaultType = screen.defaultType,
                onBack = { viewModel.navigateBack() },
                onSave = viewModel::saveItem,
                onSaveAttachment = viewModel::saveEncryptedAttachment,
                onLoadAttachment = viewModel::loadDecryptedAttachment,
                onDeleteAttachment = viewModel::deleteAttachmentFile,
                onNotify = viewModel::notifyMessage
            )
        }

        AppScreen.Settings -> {
            SettingsScreen(
                settings = uiState.settings,
                biometricAvailable = uiState.biometricAvailable,
                fingerprintAvailable = uiState.fingerprintAvailable,
                auditScore = uiState.auditReport.score,
                trashedCount = uiState.trashedItems.size,
                onBack = null,
                onUpdateSettings = viewModel::updateSettings,
                onEnableBiometric = { viewModel.enableBiometric(activity) },
                onDisableBiometric = viewModel::disableBiometric,
                onEnableFingerprint = { viewModel.enableFingerprint(activity) },
                onDisableFingerprint = viewModel::disableFingerprint,
                onOpenSecurityAudit = { viewModel.navigateTo(AppScreen.SecurityAudit) },
                onOpenTrash = { viewModel.navigateTo(AppScreen.Trash) },
                onOpenVersionInfo = { viewModel.navigateTo(AppScreen.VersionInfo) },
                onOpenAppIntro = { viewModel.navigateTo(AppScreen.AppIntro) },
                onOpenUnlockHistory = { viewModel.navigateTo(AppScreen.UnlockHistory) },
                onOpenSecurityProtection = { viewModel.navigateTo(AppScreen.SecurityProtection) },
                onOpenAiSettings = { viewModel.navigateTo(AppScreen.AiSettings) },
                aiEnabled = uiState.aiConfig.enabled,
                aiConfigured = (uiState.aiConfig.apiKey.isNotBlank() && uiState.aiConfig.baseUrl.isNotBlank()) ||
                    uiState.aiConfig.savedProfiles.isNotEmpty(),
                onOpenOnboarding = viewModel::openOnboarding,
                onChangeMasterPassword = viewModel::changeMasterPassword,
                onBuildBackup = viewModel::buildEncryptedBackup,
                onBackupExported = viewModel::markBackupExported,
                onImportBackup = viewModel::importEncryptedBackup,
                onLockNow = { viewModel.lockVault("卡包已锁定") },
                onNotify = viewModel::notifyMessage
            )
        }

        AppScreen.SecurityAudit -> {
            SecurityAuditScreen(
                report = uiState.auditReport,
                onBack = { viewModel.navigateBack() },
                onFixItem = { id, type ->
                    viewModel.navigateTo(AppScreen.Edit(id, type))
                }
            )
        }

        AppScreen.Trash -> {
            TrashScreen(
                trashedItems = uiState.trashedItems,
                onBack = { viewModel.navigateBack() },
                onRestore = viewModel::restoreFromTrash,
                onDeletePermanently = viewModel::permanentlyDelete,
                onEmptyTrash = viewModel::emptyTrash
            )
        }

        AppScreen.VersionInfo -> {
            com.koining.cardpocket.ui.screens.VersionInfoScreen(
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.AppIntro -> {
            com.koining.cardpocket.ui.screens.AppIntroScreen(
                onBack = { viewModel.navigateBack() },
                onOpenOnboarding = viewModel::openOnboarding
            )
        }

        AppScreen.UnlockHistory -> {
            com.koining.cardpocket.ui.screens.UnlockHistoryScreen(
                unlockHistory = uiState.settings.unlockHistory,
                onBack = { viewModel.navigateBack() },
                onClearHistory = {
                    viewModel.updateSettings { it.copy(unlockHistory = emptyList()) }
                    viewModel.notifyMessage("已清空解锁记录")
                }
            )
        }

        AppScreen.SecurityProtection -> {
            com.koining.cardpocket.ui.screens.SecurityProtectionScreen(
                settings = uiState.settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings,
                onOpenUnlockHistory = { viewModel.navigateTo(AppScreen.UnlockHistory) }
            )
        }

        AppScreen.AiSettings -> {
            com.koining.cardpocket.ui.screens.AiSettingsScreen(
                initialConfig = uiState.aiConfig,
                onBack = { viewModel.navigateBack() },
                onSave = { config, toast -> viewModel.saveAiConfig(config, toast) },
                onToggleEnabled = viewModel::setAiEnabled
            )
        }

        AppScreen.ToolsHub -> {
            com.koining.cardpocket.ui.screens.ToolsHubScreen(
                subscriptions = uiState.subscriptions,
                prepaidCards = uiState.prepaidCards,
                ledgerEntries = uiState.ledgerEntries,
                onOpenSubscriptions = { viewModel.navigateTo(AppScreen.Subscriptions) },
                onOpenPrepaidCards = { viewModel.navigateTo(AppScreen.PrepaidCards) },
                onOpenLedger = { viewModel.navigateTo(AppScreen.Ledger) },
                onOpenStressToy = { viewModel.navigateTo(AppScreen.StressToy) },
                onOpenDailyFortune = { viewModel.navigateTo(AppScreen.DailyFortune) },
                onOpenFocusTimer = { viewModel.navigateTo(AppScreen.FocusTimer) },
                onOpenMiniGames = { viewModel.navigateTo(AppScreen.MiniGames) }
            )
        }

        AppScreen.Subscriptions -> {
            val bankCardTitles = uiState.activeItems
                .filter { it.type == ItemType.BANK_CARD }
                .map { it.title }
            com.koining.cardpocket.ui.screens.SubscriptionsScreen(
                subscriptions = uiState.subscriptions,
                bankCardTitles = bankCardTitles,
                onBack = { viewModel.navigateBack() },
                onSave = viewModel::saveSubscription,
                onDelete = viewModel::deleteSubscription,
                onRenew = viewModel::renewSubscription
            )
        }

        AppScreen.PrepaidCards -> {
            com.koining.cardpocket.ui.screens.PrepaidCardsScreen(
                cards = uiState.prepaidCards,
                onBack = { viewModel.navigateBack() },
                onSave = viewModel::savePrepaidCard,
                onDelete = viewModel::deletePrepaidCard,
                onAdjustBalance = viewModel::adjustPrepaidCardBalance
            )
        }

        AppScreen.Ledger -> {
            val bankCardTitles = uiState.activeItems
                .filter { it.type == ItemType.BANK_CARD }
                .map { it.title }
            com.koining.cardpocket.ui.screens.LedgerScreen(
                entries = uiState.ledgerEntries,
                subscriptions = uiState.subscriptions,
                prepaidCards = uiState.prepaidCards,
                bankCardTitles = bankCardTitles,
                onBack = { viewModel.navigateBack() },
                onSave = viewModel::saveLedgerEntry,
                onDelete = viewModel::deleteLedgerEntry,
                onOpenSubscriptions = { viewModel.navigateTo(AppScreen.Subscriptions) },
                onOpenPrepaidCards = { viewModel.navigateTo(AppScreen.PrepaidCards) },
                aiConfig = uiState.aiConfig,
                onOpenAiSettings = { viewModel.navigateTo(AppScreen.AiSettings) }
            )
        }

        AppScreen.StressToy -> {
            com.koining.cardpocket.ui.screens.StressToyScreen(
                onBack = { viewModel.navigateBack() },
                aiConfig = uiState.aiConfig
            )
        }

        AppScreen.DailyFortune -> {
            com.koining.cardpocket.ui.screens.DailyFortuneScreen(
                onBack = { viewModel.navigateBack() },
                aiConfig = uiState.aiConfig,
                onOpenAiSettings = { viewModel.navigateTo(AppScreen.AiSettings) }
            )
        }

        AppScreen.FocusTimer -> {
            com.koining.cardpocket.ui.screens.FocusTimerScreen(
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.MiniGames -> {
            com.koining.cardpocket.ui.screens.MiniGamesScreen(
                onBack = { viewModel.navigateBack() }
            )
        }
    }
}
