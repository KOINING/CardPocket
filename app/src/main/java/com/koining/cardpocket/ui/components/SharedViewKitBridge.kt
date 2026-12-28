package com.koining.cardpocket.ui.components

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import com.itgsa.animation.sharedview.ViewAnimationConfig
import com.itgsa.animation.sharedview.ViewAnimationListener
import com.itgsa.animation.sharedview.ViewAnimationManager
import com.itgsa.animation.sharedview.ViewAnimationType
import com.koining.cardpocket.CardDetailActivity
import com.koining.cardpocket.ui.VaultViewModel
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Process-local bridge so CardDetailActivity accesses the live unlocked VaultViewModel
 * without ever serializing decrypted card numbers, CVVs, or passwords into an Intent.
 */
object ActiveVaultSessionBridge {
    private var viewModelRef: WeakReference<VaultViewModel>? = null

    /** Prevents MainActivity.ON_STOP from locking the vault during internal Detail launch. */
    @Volatile
    var isInternalNavigation: Boolean = false

    fun attach(viewModel: VaultViewModel) {
        viewModelRef = WeakReference(viewModel)
    }

    fun get(): VaultViewModel? = viewModelRef?.get()

    fun clear() {
        isInternalNavigation = false
    }
}

/**
 * Integration layer for ITGSA SharedView Kit (一镜到底 / 无缝动画).
 * Uses runtime capability detection only — never hardcodes OEM brand or OS version.
 * Covers all vault item cards (bank cards, Google accounts, accounts, custom/ID cards, TOTP cards).
 */
object SharedViewKitBridge {
    const val EXTRA_ITEM_ID = "extra_item_id"
    const val EXTRA_ORIGIN_BOUNDS = "extra_origin_bounds"
    const val EXTRA_ORIGIN_RADIUS = "extra_origin_radius"

    fun protocolVersion(): Int = runCatching {
        ViewAnimationManager.isViewAnimationSupported()
    }.getOrDefault(0)

    fun isSupported(): Boolean = protocolVersion() > 0

    fun statusLabel(): String {
        val version = protocolVersion()
        return if (version > 0) {
            val verText = runCatching {
                ViewAnimationManager.toVersionString(version)
            }.getOrDefault(version.toString())
            "已支持 (v$verText)"
        } else {
            "未声明支持（自动使用内置转场）"
        }
    }

    fun launchItemDetail(
        activity: Activity,
        itemId: String,
        originBounds: Rect?,
        radiusPx: Float,
        snapshotBitmap: Bitmap?,
        onFallback: () -> Unit
    ) {
        if (!isSupported() || originBounds == null || originBounds.isEmpty) {
            onFallback()
            return
        }

        val configBundle = runCatching {
            ViewAnimationConfig()
                .setRadius(radiusPx)
                .setBounds(originBounds)
                .toBundle()
        }.getOrNull()

        val listener = object : ViewAnimationListener {
            override fun onAnimationStart(mode: Int) = Unit
            override fun onAnimationCancel(mode: Int) = Unit
            override fun onAnimationEnd(mode: Int) = Unit
        }

        val options = runCatching {
            if (snapshotBitmap != null && !snapshotBitmap.isRecycled) {
                ViewAnimationManager.makeViewAnimationOptions(
                    snapshotBitmap,
                    originBounds,
                    radiusPx,
                    configBundle,
                    listener
                )
            } else {
                ViewAnimationManager.makeViewAnimationOptions(
                    activity.window.decorView,
                    configBundle,
                    listener
                )
            }
        }.getOrNull()

        if (options == null) {
            onFallback()
            return
        }

        val intent = Intent(activity, CardDetailActivity::class.java).apply {
            putExtra(EXTRA_ITEM_ID, itemId)
            putExtra(EXTRA_ORIGIN_BOUNDS, originBounds)
            putExtra(EXTRA_ORIGIN_RADIUS, radiusPx)
        }

        runCatching {
            ActiveVaultSessionBridge.isInternalNavigation = true
            activity.startActivity(intent, options.toBundle())
        }.onFailure {
            ActiveVaultSessionBridge.isInternalNavigation = false
            onFallback()
        }
    }

    fun launchBankCardDetail(
        activity: Activity,
        itemId: String,
        originBounds: Rect?,
        radiusPx: Float,
        cardBitmap: Bitmap?,
        onFallback: () -> Unit
    ) = launchItemDetail(
        activity = activity,
        itemId = itemId,
        originBounds = originBounds,
        radiusPx = radiusPx,
        snapshotBitmap = cardBitmap,
        onFallback = onFallback
    )

    fun applyReturnTransition(
        activity: Activity,
        originBounds: Rect?,
        radiusPx: Float
    ) {
        if (!isSupported()) return
        runCatching {
            val config = ViewAnimationConfig()
                .setRadius(radiusPx)
                .setBackAnimType(ViewAnimationType.VIEW_ANIM_DEFAULT)
            if (originBounds != null && !originBounds.isEmpty) {
                config.setBounds(originBounds)
            }
            ViewAnimationManager.overrideViewAnimationTransition(activity, config.toBundle())
        }
    }
}

/**
 * Reusable wrapper that tracks on-screen bounds and captures a hardware-accelerated snapshot
 * for ITGSA SharedView Kit seamless launch/return transitions on any card composable.
 * Safe in software-rendered unit tests (Robolectric).
 */
@Composable
fun SharedViewOriginBox(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (captureAndLaunch: ((Rect, Bitmap?) -> Unit) -> Unit) -> Unit
) {
    val hostView = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    val lastScreenBounds = remember { Rect() }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val boundsInWindow = coords.boundsInWindow()
                val viewLoc = IntArray(2)
                hostView.getLocationOnScreen(viewLoc)
                lastScreenBounds.set(
                    (boundsInWindow.left + viewLoc[0]).toInt(),
                    (boundsInWindow.top + viewLoc[1]).toInt(),
                    (boundsInWindow.right + viewLoc[0]).toInt(),
                    (boundsInWindow.bottom + viewLoc[1]).toInt()
                )
            }
            .drawWithContent {
                if (enabled && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                    graphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(graphicsLayer)
                } else {
                    drawContent()
                }
            }
    ) {
        content { onCaptured ->
            val boundsCopy = Rect(lastScreenBounds)
            coroutineScope.launch {
                val bmp = if (enabled) {
                    runCatching {
                        graphicsLayer.toImageBitmap().asAndroidBitmap()
                    }.getOrNull()
                } else {
                    null
                }
                onCaptured(boundsCopy, bmp)
            }
        }
    }
}
