package com.pomodoro.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.pomodoro.app.MainActivity
import com.pomodoro.app.R
import com.pomodoro.app.service.PomodoroTimerService

class PomodoroWidget : AppWidgetProvider() {
    
    companion object {
        const val ACTION_PLAY_PAUSE = "com.pomodoro.app.widget.ACTION_PLAY_PAUSE"
        const val ACTION_RESET = "com.pomodoro.app.widget.ACTION_RESET"
        const val ACTION_UPDATE_WIDGET = "com.pomodoro.app.widget.ACTION_UPDATE_WIDGET"
        
        fun updateWidget(context: Context, timeLeft: String, sessionType: String, isRunning: Boolean, pomodorosToday: Int) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, PomodoroWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId, timeLeft, sessionType, isRunning, pomodorosToday)
            }
        }
    }
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, "25:00", "Trabajo", false, 0)
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        when (intent.action) {
            ACTION_PLAY_PAUSE -> {
                val serviceIntent = Intent(context, PomodoroTimerService::class.java).apply {
                    action = PomodoroTimerService.ACTION_TOGGLE
                }
                context.startService(serviceIntent)
            }
            ACTION_RESET -> {
                val serviceIntent = Intent(context, PomodoroTimerService::class.java).apply {
                    action = PomodoroTimerService.ACTION_RESET
                }
                context.startService(serviceIntent)
            }
            ACTION_UPDATE_WIDGET -> {
                val timeLeft = intent.getStringExtra("timeLeft") ?: "25:00"
                val sessionType = intent.getStringExtra("sessionType") ?: "Trabajo"
                val isRunning = intent.getBooleanExtra("isRunning", false)
                val pomodorosToday = intent.getIntExtra("pomodorosToday", 0)
                
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, PomodoroWidget::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
                
                for (appWidgetId in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, appWidgetId, timeLeft, sessionType, isRunning, pomodorosToday)
                }
            }
        }
    }

    override fun onEnabled(context: Context) {
        // Widget enabled
    }

    override fun onDisabled(context: Context) {
        // Widget disabled
    }
}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    timeLeft: String = "25:00",
    sessionType: String = "Trabajo",
    isRunning: Boolean = false,
    pomodorosToday: Int = 0
) {
    val views = RemoteViews(context.packageName, R.layout.pomodoro_widget)
    
    // Actualizar textos
    views.setTextViewText(R.id.widget_timer_text, timeLeft)
    views.setTextViewText(R.id.widget_session_type, sessionType)
    views.setTextViewText(R.id.widget_pomodoro_count, "🍅 $pomodorosToday hoy")
    
    // Botón Play/Pause
    val playPauseIcon = if (isRunning) {
        android.R.drawable.ic_media_pause
    } else {
        android.R.drawable.ic_media_play
    }
    views.setImageViewResource(R.id.widget_play_pause_button, playPauseIcon)
    
    // Intent para abrir la app
    val openAppIntent = Intent(context, MainActivity::class.java)
    val openAppPendingIntent = PendingIntent.getActivity(
        context,
        0,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_timer_text, openAppPendingIntent)
    
    // Intent para Play/Pause
    val playPauseIntent = Intent(context, PomodoroWidget::class.java).apply {
        action = PomodoroWidget.ACTION_PLAY_PAUSE
    }
    val playPausePendingIntent = PendingIntent.getBroadcast(
        context,
        1,
        playPauseIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_play_pause_button, playPausePendingIntent)
    
    // Intent para Reset
    val resetIntent = Intent(context, PomodoroWidget::class.java).apply {
        action = PomodoroWidget.ACTION_RESET
    }
    val resetPendingIntent = PendingIntent.getBroadcast(
        context,
        2,
        resetIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_reset_button, resetPendingIntent)
    
    // Actualizar widget
    appWidgetManager.updateAppWidget(appWidgetId, views)
}
