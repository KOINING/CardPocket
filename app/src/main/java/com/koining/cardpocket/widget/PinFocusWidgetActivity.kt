package com.koining.cardpocket.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast

/**
 * Translucent, no-UI trampoline activity for the launcher shortcut "添加时钟小组件".
 * Triggers AppWidgetManager.requestPinAppWidget directly over the home screen
 * without launching MainActivity or prompting for vault/biometric unlock.
 */
class PinFocusWidgetActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, FocusClockWidgetProvider::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            val ok = runCatching {
                manager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
            if (!ok) {
                Toast.makeText(
                    this,
                    "请在桌面长按空白处进入小组件添加「专注时钟」",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(
                this,
                "当前桌面不支持一键添加，请在桌面组件库搜索「专注时钟」",
                Toast.LENGTH_SHORT
            ).show()
        }
        finish()
    }
}
