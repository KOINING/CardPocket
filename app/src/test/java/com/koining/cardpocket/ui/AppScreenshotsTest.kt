package com.koining.cardpocket.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.koining.cardpocket.data.AccountData
import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.SampleDataProvider
import com.koining.cardpocket.data.VaultItem
import com.koining.cardpocket.data.VaultSettings
import com.koining.cardpocket.security.SecurityAuditAnalyzer
import com.koining.cardpocket.ui.components.ColorOsFloatingNavBar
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-420dpi")
class AppScreenshotsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val outputDir: File by lazy {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let {
            if (it.name == "app") it.parentFile else it
        }
        File(projectRoot, "docs/screenshots").apply { mkdirs() }
    }

    private val cjkTypography: Typography by lazy {
        val notoFile = File("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc")
        val family = if (notoFile.exists()) {
            val tf = Typeface.Builder(notoFile).setTtcIndex(2).build()
            FontFamily(tf)
        } else {
            FontFamily.Default
        }
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = family),
            displayMedium = base.displayMedium.copy(fontFamily = family),
            displaySmall = base.displaySmall.copy(fontFamily = family),
            headlineLarge = base.headlineLarge.copy(fontFamily = family),
            headlineMedium = base.headlineMedium.copy(fontFamily = family),
            headlineSmall = base.headlineSmall.copy(fontFamily = family),
            titleLarge = base.titleLarge.copy(fontFamily = family),
            titleMedium = base.titleMedium.copy(fontFamily = family),
            titleSmall = base.titleSmall.copy(fontFamily = family),
            bodyLarge = base.bodyLarge.copy(fontFamily = family),
            bodyMedium = base.bodyMedium.copy(fontFamily = family),
            bodySmall = base.bodySmall.copy(fontFamily = family),
            labelLarge = base.labelLarge.copy(fontFamily = family),
            labelMedium = base.labelMedium.copy(fontFamily = family),
            labelSmall = base.labelSmall.copy(fontFamily = family)
        )
    }

    private fun captureScreen(fileName: String, content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CardPocketTheme(darkTheme = false, typography = cjkTypography) {
                content()
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.runOnIdle {
            val rootView = composeRule.activity.window.decorView.findViewById<android.view.View>(android.R.id.content)
            val width = rootView.width.coerceAtLeast(1)
            val height = rootView.height.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            rootView.draw(canvas)
            val outFile = File(outputDir, fileName)
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()
        }
    }

    private fun demoItems(): List<VaultItem> {
        val base = SampleDataProvider.createSampleItems()
        val extraAccount = VaultItem(
            type = ItemType.ACCOUNT,
            title = "个人邮箱账号",
            subtitle = "user@example.com",
            tags = listOf("个人", "常用"),
            account = AccountData(
                serviceName = "Mail",
                username = "user@example.com",
                password = "password123",
                totpSecret = ""
            )
        )
        return base + extraAccount
    }

    @Test
    fun capture00Onboarding() {
        captureScreen("00_onboarding.png") {
            com.koining.cardpocket.ui.screens.OnboardingScreen(
                isReplay = false,
                onFinish = {}
            )
        }
    }

    @Test
    fun capture01LockScreen() {
        captureScreen("01_lock_screen.png") {
            LockScreen(
                hasVault = true,
                isLoading = false,
                authError = null,
                biometricReadyToUnlock = true,
                onCreateVault = { _, _ -> },
                onUnlockVault = {},
                onBiometricUnlock = {}
            )
        }
    }

    @Test
    fun capture02VaultHome() {
        val items = demoItems()
        val state = VaultUiState(
            hasVault = true,
            isUnlocked = true,
            items = items
        )
        captureScreen("02_vault_home.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                VaultHomeScreen(
                    uiState = state,
                    onSearchChange = {},
                    onSelectFilter = {},
                    onOpenItem = {},
                    onAddItem = {},
                    onToggleFavorite = {},
                    onCopySensitive = { _, _ -> },
                    onOpenSecurityAudit = {},
                    onOpenSettings = {},
                    onLockNow = {},
                    onLoadSamples = {}
                )
                com.koining.cardpocket.ui.components.FloatingAddIslandButton(
                    onClick = {},
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 22.dp, bottom = 92.dp)
                )
                ColorOsFloatingNavBar(
                    selectedTab = MainTab.VAULT,
                    hasAuditWarning = state.auditReport.score < 75,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    @Test
    fun capture03TotpHub() {
        val items = demoItems()
        captureScreen("03_totp_hub.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                TotpHubScreen(
                    items = items,
                    onOpenItem = {},
                    onAddAccount = {},
                    onCopyCode = { _, _ -> }
                )
                com.koining.cardpocket.ui.components.FloatingAddIslandButton(
                    onClick = {},
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 22.dp, bottom = 92.dp)
                )
                ColorOsFloatingNavBar(
                    selectedTab = MainTab.TOTP,
                    hasAuditWarning = true,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    @Test
    fun capture04SecurityAudit() {
        val items = demoItems()
        val report = SecurityAuditAnalyzer.analyze(items)
        captureScreen("04_security_audit.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                SecurityAuditScreen(
                    report = report,
                    onBack = null,
                    onFixItem = { _, _ -> }
                )
                ColorOsFloatingNavBar(
                    selectedTab = MainTab.AUDIT,
                    hasAuditWarning = report.score < 75,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    @Test
    fun capture05Settings() {
        val settings = VaultSettings(
            autoLockMinutes = 3,
            preventScreenshots = true,
            lockOnBackground = true,
            biometricEnabled = true
        )
        captureScreen("05_settings.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                SettingsScreen(
                    settings = settings,
                    biometricAvailable = true,
                    auditScore = 71,
                    trashedCount = 1,
                    onBack = null,
                    onUpdateSettings = {},
                    onEnableBiometric = {},
                    onDisableBiometric = {},
                    onOpenSecurityAudit = {},
                    onOpenTrash = {},
                    onChangeMasterPassword = { _, _, _ -> },
                    onBuildBackup = { _, _ -> },
                    onImportBackup = { _, _, _, _ -> },
                    onLockNow = {},
                    onNotify = {}
                )
                ColorOsFloatingNavBar(
                    selectedTab = MainTab.SETTINGS,
                    hasAuditWarning = true,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    @Test
    fun capture06ItemDetail() {
        val bankCardItem = SampleDataProvider.createSampleItems()[1]
        captureScreen("06_item_detail.png") {
            ItemDetailScreen(
                item = bankCardItem,
                onBack = {},
                onEdit = {},
                onToggleFavorite = {},
                onDelete = {},
                onCopySensitive = { _, _ -> }
            )
        }
    }

    @Test
    fun capture07EditItem() {
        val bankCardItem = SampleDataProvider.createSampleItems()[0]
        captureScreen("07_edit_item.png") {
            EditItemScreen(
                existingItem = bankCardItem,
                defaultType = ItemType.BANK_CARD,
                onBack = {},
                onSave = {}
            )
        }
    }

    @Test
    fun capture08Trash() {
        val trashed = SampleDataProvider.createSampleItems()
            .take(2)
            .map { it.copy(deletedAt = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000) }
        captureScreen("08_trash.png") {
            TrashScreen(
                trashedItems = trashed,
                onBack = {},
                onRestore = {},
                onDeletePermanently = {},
                onEmptyTrash = {}
            )
        }
    }
}
