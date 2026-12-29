package com.koining.cardpocket.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles manual dismissal of the FocusTimer Live Update notification so
 * we respect the user's swipe and avoid immediately reposting it.
 */
class FocusLiveUpdateDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == FocusLiveUpdateHelper.ACTION_LIVE_UPDATE_DISMISSED) {
            FocusLiveUpdateHelper.onUserDismissed()
        }
    }
}
