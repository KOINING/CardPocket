package com.koining.cardpocket.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.koining.cardpocket.MainActivity
import com.koining.cardpocket.R
import com.koining.cardpocket.security.FocusLiveUpdateHelper
import com.koining.cardpocket.ui.screens.FocusStatsCalculator
import java.time.LocalDate

/**
 * Lightweight home-screen widget displaying a live native TextClock and today's focus minutes.
 * Tapping the widget opens CardPocket directly into FocusTimerScreen.
 */
class FocusClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "cardpocket_focus_timer_prefs"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, FocusClockWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun buildPreviewRemoteViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val todayKey = FocusStatsCalculator.KEY_FOCUS_MINUTES_PREFIX + LocalDate.now().toString()
            val minutes = prefs.getInt(todayKey, 0)
            return RemoteViews(context.packageName, R.layout.widget_focus_clock).apply {
                setTextViewText(R.id.widget_focus_minutes, "今日专注 $minutes 分钟")
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(FocusLiveUpdateHelper.EXTRA_OPEN_FOCUS_TIMER, true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 1000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = buildPreviewRemoteViews(context).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
