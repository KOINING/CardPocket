package com.koining.cardpocket.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast

/**
 * Translucent, no-UI trampoline activity for the launcher shortcut "添加时钟小组件".
 * - Disables window transition animations and uses an isolated taskAffinity to avoid desktop flicker.
 * - Passes EXTRA_APPWIDGET_PREVIEW RemoteViews so the system pin sheet shows the real clock preview.
 * - Delays slightly and retries once so ColorOS launcher finishes closing its shortcut popup cleanly.
 */
class PinFocusWidgetActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        suppressTransition()

        handler.postDelayed({
            tryPinWidget(allowRetry = true)
        }, 120L)
    }

    private fun tryPinWidget(allowRetry: Boolean) {
        if (isFinishing || isDestroyed) return
        val manager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, FocusClockWidgetProvider::class.java)
        if (!manager.isRequestPinAppWidgetSupported) {
            Toast.makeText(
                this,
                "当前桌面不支持一键添加，请在桌面组件库搜索「专注时钟」",
                Toast.LENGTH_SHORT
            ).show()
            finishSilently()
            return
        }

        val extras = Bundle().apply {
            putParcelable(
                AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,
                FocusClockWidgetProvider.buildPreviewRemoteViews(this@PinFocusWidgetActivity)
            )
        }
        val ok = runCatching {
            manager.requestPinAppWidget(provider, extras, null)
        }.getOrDefault(false)

        if (ok) {
            finishSilently()
        } else if (allowRetry) {
            handler.postDelayed({
                tryPinWidget(allowRetry = false)
            }, 220L)
        } else {
            Toast.makeText(
                this,
                "请在桌面长按空白处进入小组件添加「专注时钟」",
                Toast.LENGTH_SHORT
            ).show()
            finishSilently()
        }
    }

    private fun finishSilently() {
        finish()
        suppressTransition()
    }

    @Suppress("DEPRECATION")
    private fun suppressTransition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
