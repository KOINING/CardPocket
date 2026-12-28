package com.koining.cardpocket

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.koining.cardpocket.ui.components.ActiveVaultSessionBridge.attach(viewModel)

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

            LaunchedEffect(uiState.settings.preventScreenshots) {
                if (uiState.settings.preventScreenshots) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            CardPocketTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.koining.cardpocket.ui.components.LocalLuminousEffectEnabled provides uiState.settings.luminousEffectEnabled
                ) {
                    CardPocketAppRoot(
                        activity = this@MainActivity,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        viewModel.recordUserActivity()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun CardPocketAppRoot(
    activity: FragmentActivity,
    viewModel: VaultViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var backProgress by remember { mutableFloatStateOf(0f) }

    val animBackProgress by animateFloatAsState(
        targetValue = backProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 700f
        ),
        label = "predictive_back_progress"
    )

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    PredictiveBackHandler(enabled = uiState.isUnlocked && uiState.currentScreen != AppScreen.Home) { progress ->
        try {
            progress.collect { backEvent ->
                backProgress = backEvent.progress
            }
            backProgress = 0f
            viewModel.navigateBack()
        } catch (_: CancellationException) {
            backProgress = 0f
        }
    }

    val activeMainTab: MainTab? = if (!uiState.isUnlocked || uiState.showOnboarding) {
        null
    } else {
        when (uiState.currentScreen) {
            AppScreen.Home -> MainTab.VAULT
            AppScreen.TotpHub -> MainTab.TOTP
            AppScreen.SecurityAudit -> MainTab.AUDIT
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
            val lastScreenRef = remember { mutableStateOf(uiState.currentScreen) }
            val returningBankCardId = remember(uiState.currentScreen) {
                val prev = lastScreenRef.value
                lastScreenRef.value = uiState.currentScreen
                if (prev is AppScreen.Detail && uiState.currentScreen == AppScreen.Home) {
                    prev.itemId
                } else {
                    null
                }
            }
            SharedTransitionLayout {
                CompositionLocalProvider(
                    com.koining.cardpocket.ui.components.LocalSharedTransitionScope provides this@SharedTransitionLayout,
                    com.koining.cardpocket.ui.components.LocalReturningBankCardId provides returningBankCardId
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val screenWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val p = animBackProgress.coerceIn(0f, 1f)
                        val showPrevPreview = p > 0.002f && uiState.currentScreen != AppScreen.Home
                        val prevScreen = uiState.backStack.lastOrNull() ?: AppScreen.Home

                        // ColorOS-style lower layer: actual previous screen slides in from left parallax offset
                        if (showPrevPreview) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = -0.28f * (1f - p) * screenWidthPx
                                    }
                            ) {
                                CompositionLocalProvider(
                                    com.koining.cardpocket.ui.components.LocalNavAnimatedVisibilityScope provides null
                                ) {
                                    RenderAppScreen(
                                        screen = prevScreen,
                                        activity = activity,
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        isPreview = true
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.22f * (1f - p)))
                                        .pointerInput(Unit) {}
                                )
                            }
                        }

                        // ColorOS-style upper layer: current screen slides right out with rounded left corners & edge shadow
                        AnimatedContent(
                            targetState = uiState.currentScreen,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(280)) + scaleIn(initialScale = 0.975f, animationSpec = tween(300)))
                                    .togetherWith(fadeOut(animationSpec = tween(200)))
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = p * screenWidthPx
                                    shape = RoundedCornerShape(
                                        topStart = (28f * p).dp,
                                        bottomStart = (28f * p).dp
                                    )
                                    clip = p > 0.002f
                                    shadowElevation = if (p > 0.002f) 24.dp.toPx() else 0f
                                },
                            label = "fluid_screen_transition"
                        ) { screen ->
                            CompositionLocalProvider(
                                com.koining.cardpocket.ui.components.LocalNavAnimatedVisibilityScope provides this@AnimatedContent
                            ) {
                                RenderAppScreen(
                                    screen = screen,
                                    activity = activity,
                                    viewModel = viewModel,
                                    uiState = uiState,
                                    isPreview = false
                                )
                            }
                        }
                    }
                }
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
                            MainTab.AUDIT -> AppScreen.SecurityAudit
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
    uiState: VaultUiState,
    isPreview: Boolean = false
) {
    when (screen) {
        AppScreen.Home -> {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val cardRadiusPx = with(density) { 24.dp.toPx() }
            VaultHomeScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectFilter = viewModel::selectFilter,
                onOpenItem = { id -> viewModel.navigateTo(AppScreen.Detail(id)) },
                onOpenBankCardWithOrigin = { id, bounds, bmp ->
                    com.koining.cardpocket.ui.components.SharedViewKitBridge.launchBankCardDetail(
                        activity = activity,
                        itemId = id,
                        originBounds = bounds,
                        radiusPx = cardRadiusPx,
                        cardBitmap = bmp,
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
            TotpHubScreen(
                items = uiState.activeItems,
                onOpenItem = { id -> viewModel.navigateTo(AppScreen.Detail(id)) },
                onAddAccount = { viewModel.navigateTo(AppScreen.Edit(null, ItemType.ACCOUNT)) },
                onCopyCode = viewModel::copySensitive
            )
        }

        is AppScreen.Detail -> {
            val item = uiState.activeItems.find { it.id == screen.itemId }
            if (item == null) {
                if (!isPreview) {
                    LaunchedEffect(screen.itemId) {
                        viewModel.navigateBack()
                    }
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
                    onNotify = viewModel::notifyMessage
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
                onOpenSecurityAudit = { viewModel.navigateTo(AppScreen.SecurityAudit, clearStack = true) },
                onOpenTrash = { viewModel.navigateTo(AppScreen.Trash) },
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
                onBack = null,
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
    }
}
