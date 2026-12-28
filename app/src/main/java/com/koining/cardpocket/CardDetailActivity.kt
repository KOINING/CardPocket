package com.koining.cardpocket

import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.koining.cardpocket.ui.AppScreen
import com.koining.cardpocket.ui.components.ActiveVaultSessionBridge
import com.koining.cardpocket.ui.components.LocalLuminousEffectEnabled
import com.koining.cardpocket.ui.components.LuminousToastHost
import com.koining.cardpocket.ui.components.SharedViewKitBridge
import com.koining.cardpocket.ui.screens.ItemDetailScreen
import com.koining.cardpocket.ui.theme.CardPocketTheme

/**
 * Dedicated Detail Activity used when the device ROM supports ITGSA SharedView Kit
 * so all card types (bank cards, Google accounts, accounts, custom/ID cards, TOTP cards)
 * open/return with the vendor's native seamless window transition.
 * Reads live state from [ActiveVaultSessionBridge]; never receives plaintext secrets via Intent.
 */
class CardDetailActivity : FragmentActivity() {

    private var originBounds: Rect? = null
    private var originRadiusPx: Float = 0f
    private var isReturningToMain: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ActiveVaultSessionBridge.isInternalNavigation = false

        val itemId = intent.getStringExtra(SharedViewKitBridge.EXTRA_ITEM_ID)
        originBounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(SharedViewKitBridge.EXTRA_ORIGIN_BOUNDS, Rect::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(SharedViewKitBridge.EXTRA_ORIGIN_BOUNDS)
        }
        originRadiusPx = intent.getFloatExtra(SharedViewKitBridge.EXTRA_ORIGIN_RADIUS, 0f)

        val viewModel = ActiveVaultSessionBridge.get()
        if (viewModel == null || itemId.isNullOrBlank()) {
            finish()
            return
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(uiState.settings.preventScreenshots) {
                if (uiState.settings.preventScreenshots) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            LaunchedEffect(uiState.isUnlocked) {
                if (!uiState.isUnlocked) {
                    isReturningToMain = true
                    finish()
                }
            }

            LaunchedEffect(Unit) {
                viewModel.messages.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            val finishWithSharedTransition = {
                isReturningToMain = true
                ActiveVaultSessionBridge.isInternalNavigation = true
                SharedViewKitBridge.applyReturnTransition(
                    activity = this@CardDetailActivity,
                    originBounds = originBounds,
                    radiusPx = originRadiusPx
                )
                finish()
            }

            BackHandler {
                finishWithSharedTransition()
            }

            CardPocketTheme(themeMode = uiState.settings.themeMode) {
                CompositionLocalProvider(
                    LocalLuminousEffectEnabled provides uiState.settings.luminousEffectEnabled
                ) {
                    val item = uiState.activeItems.find { it.id == itemId }
                    if (item == null) {
                        LaunchedEffect(itemId) {
                            finishWithSharedTransition()
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ItemDetailScreen(
                                item = item,
                                onBack = finishWithSharedTransition,
                                onEdit = {
                                    isReturningToMain = true
                                    ActiveVaultSessionBridge.isInternalNavigation = true
                                    viewModel.navigateTo(AppScreen.Edit(item.id, item.type))
                                    finish()
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                                onDelete = {
                                    viewModel.moveToTrash(item.id)
                                    finishWithSharedTransition()
                                },
                                onCopySensitive = viewModel::copySensitive,
                                onLoadAttachment = viewModel::loadDecryptedAttachment,
                                onNotify = viewModel::notifyMessage,
                                fingerprintUnlockEnabled = uiState.fingerprintReadyToUnlock ||
                                    (uiState.settings.fingerprintEnabled && uiState.fingerprintAvailable),
                                onRequestBiometricReveal = { label, onVerified, onFallback ->
                                    viewModel.authenticateForSensitiveReveal(
                                        activity = this@CardDetailActivity,
                                        fieldLabel = label,
                                        onVerified = onVerified,
                                        onFallbackPassword = onFallback
                                    )
                                },
                                onVerifyMasterPassword = viewModel::verifyMasterPasswordForReveal
                            )

                            LuminousToastHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isReturningToMain && !isFinishing) {
            ActiveVaultSessionBridge.get()?.onAppBackgrounded()
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        ActiveVaultSessionBridge.get()?.recordUserActivity()
    }
}
