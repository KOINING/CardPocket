package com.koining.cardpocket.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Copies sensitive data to the system clipboard with Android 13+ sensitive flag
 * and automatically clears the clipboard after [autoClearDelayMs].
 */
class ClipboardGuard(
    context: Context,
    private val scope: CoroutineScope,
    private val autoClearDelayMs: Long = 30_000L
) {
    private val clipboard =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private var clearJob: Job? = null

    fun copySensitive(
        label: String,
        value: String,
        delayMs: Long = autoClearDelayMs
    ) {
        val clip = ClipData.newPlainText(label, value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)

        clearJob?.cancel()
        if (delayMs > 0L) {
            clearJob = scope.launch {
                delay(delayMs)
                val currentText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
                if (currentText == value) {
                    clearNow()
                }
            }
        } else {
            clearJob = null
        }
    }

    fun clearNow() {
        clearJob?.cancel()
        clearJob = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            clipboard.clearPrimaryClip()
        } else {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
    }
}
