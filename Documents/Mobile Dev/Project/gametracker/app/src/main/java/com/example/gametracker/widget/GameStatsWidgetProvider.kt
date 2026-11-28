package com.example.gametracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.gametracker.MainActivity
import com.example.gametracker.R
import com.example.gametracker.data.GameDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GameStatsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        val exceptionHandler = CoroutineExceptionHandler { _, error ->
            Log.e(TAG, "Failed to update game statistics widget", error)
        }
        CoroutineScope(Dispatchers.IO + exceptionHandler).launch {
            try {
                val games = GameDatabase.getInstance(context).gameDao().getAllGames()
                val gameCount = games.size
                val completedCount = games.count { it.completed }
                val trophyCount = games.sumOf { it.trophyCount.toLong() }
                val trophyMax = games.sumOf { it.trophyMax.toLong() }
                val favouriteCount = games.count { it.favourite }
                val totalHoursPlayed = games.sumOf { it.hoursPlayed.toLong() }

                appWidgetIds.forEach { appWidgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_game_stats).apply {
                        setTextViewText(R.id.widget_title, context.getString(R.string.home_title))
                        setTextViewText(R.id.widget_overview, context.getString(R.string.overview))
                        setTextViewText(R.id.widget_games_value, gameCount.toString())
                        setTextViewText(R.id.widget_completed_value, completedCount.toString())
                        setTextViewText(
                            R.id.widget_trophies_value,
                            context.getString(
                                R.string.widget_trophy_value,
                                trophyCount,
                                trophyMax,
                            ),
                        )
                        setTextViewText(R.id.widget_favourites_value, favouriteCount.toString())
                        setTextViewText(R.id.widget_hours_value, totalHoursPlayed.toString())

                        val launchIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        val pendingIntent = PendingIntent.getActivity(
                            context,
                            appWidgetId,
                            launchIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                        )
                        setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "GameStatsWidgetProvider"

        fun requestUpdate(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, GameStatsWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
            if (appWidgetIds.isEmpty()) return

            val intent = Intent(context, GameStatsWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
            }
            context.sendBroadcast(intent)
        }
    }
}
