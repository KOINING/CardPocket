package com.koining.cardpocket.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles manual dismissal and quick-action buttons (pause/resume, stop)
 * from the FocusTimer Live Update notification.
 */
class FocusLiveUpdateDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            FocusLiveUpdateHelper.ACTION_LIVE_UPDATE_DISMISSED -> {
                FocusLiveUpdateHelper.onUserDismissed()
            }
            FocusLiveUpdateHelper.ACTION_LIVE_UPDATE_TOGGLE_PAUSE -> {
                FocusLiveUpdateHelper.emitCommand(FocusLiveUpdateHelper.Command.TOGGLE_PAUSE)
            }
            FocusLiveUpdateHelper.ACTION_LIVE_UPDATE_STOP -> {
                FocusLiveUpdateHelper.emitCommand(FocusLiveUpdateHelper.Command.STOP)
                FocusLiveUpdateHelper.cancel(context)
            }
        }
    }
}
