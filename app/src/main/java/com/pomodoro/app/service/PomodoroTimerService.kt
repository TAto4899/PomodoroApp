package com.pomodoro.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.pomodoro.app.MainActivity
import com.pomodoro.app.R
import com.pomodoro.app.widget.PomodoroWidget
import kotlinx.coroutines.*

class PomodoroTimerService : Service() {
    
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null
    private var timeLeftInSeconds = 0
    private var sessionType = "WORK"
    private var isRunning = false
    
    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_UPDATE = "ACTION_UPDATE"
        const val ACTION_TOGGLE = "ACTION_TOGGLE"
        const val ACTION_RESET = "ACTION_RESET"
        
        const val EXTRA_TIME_SECONDS = "EXTRA_TIME_SECONDS"
        const val EXTRA_SESSION_TYPE = "EXTRA_SESSION_TYPE"
        
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "pomodoro_timer_channel"
        
        private const val BROADCAST_ACTION = "com.pomodoro.app.TIMER_UPDATE"
        const val EXTRA_TIME_LEFT = "EXTRA_TIME_LEFT"
        const val EXTRA_IS_RUNNING = "EXTRA_IS_RUNNING"
        const val EXTRA_IS_COMPLETE = "EXTRA_IS_COMPLETE"
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val newTime = intent.getIntExtra(EXTRA_TIME_SECONDS, 25 * 60)
                val newSession = intent.getStringExtra(EXTRA_SESSION_TYPE) ?: "WORK"
                
                // Si ya está corriendo y el tiempo es el mismo, no hacer nada
                if (isRunning && timeLeftInSeconds > 0) {
                    return START_STICKY
                }
                
                // Actualizar tiempo y sesión
                timeLeftInSeconds = newTime
                sessionType = newSession
                startTimer()
            }
            ACTION_PAUSE -> {
                pauseTimer()
            }
            ACTION_RESUME -> {
                resumeTimer()
            }
            ACTION_STOP -> {
                stopTimer()
            }
            ACTION_UPDATE -> {
                timeLeftInSeconds = intent.getIntExtra(EXTRA_TIME_SECONDS, timeLeftInSeconds)
                sessionType = intent.getStringExtra(EXTRA_SESSION_TYPE) ?: sessionType
                if (isRunning) {
                    updateTimerNotification()
                }
            }
            ACTION_TOGGLE -> {
                if (isRunning) {
                    pauseTimer()
                } else {
                    resumeTimer()
                }
            }
            ACTION_RESET -> {
                stopTimer()
            }
        }
        return START_STICKY
    }
    
    private fun startTimer() {
        // Cancelar job anterior si existe
        timerJob?.cancel()
        
        isRunning = true
        
        // Mostrar notificación foreground
        startForeground(NOTIFICATION_ID, createTimerNotification())
        
        // Log para debug
        android.util.Log.d("PomodoroTimer", "Starting timer with $timeLeftInSeconds seconds")
        
        timerJob = serviceScope.launch {
            while (timeLeftInSeconds > 0 && isRunning) {
                delay(1000)
                timeLeftInSeconds--
                
                // Log para debug
                android.util.Log.d("PomodoroTimer", "Tick: $timeLeftInSeconds seconds left")
                
                // Siempre enviar broadcast para actualizar UI
                broadcastUpdate()
                
                // Actualizar notificación cada segundo para mantenerla sincronizada
                updateTimerNotification()
                
                if (timeLeftInSeconds == 0) {
                    onTimerComplete()
                }
            }
            
            android.util.Log.d("PomodoroTimer", "Timer stopped. isRunning=$isRunning, timeLeft=$timeLeftInSeconds")
        }
    }
    
    private fun resumeTimer() {
        if (!isRunning && timeLeftInSeconds > 0) {
            startTimer()
        }
    }
    
    private fun pauseTimer() {
        isRunning = false
        timerJob?.cancel()
        updateTimerNotification()
        broadcastUpdate()
    }
    
    private fun stopTimer() {
        isRunning = false
        timerJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    
    private fun onTimerComplete() {
        isRunning = false
        timerJob?.cancel()
        
        // Mostrar notificación de evento completado
        showCompletionNotification()
        
        broadcastComplete()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    
    private fun createTimerNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val pauseIntent = Intent(this, PomodoroTimerService::class.java).apply {
            action = if (isRunning) ACTION_PAUSE else ACTION_RESUME
        }
        val pausePendingIntent = PendingIntent.getService(
            this, 1, pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val stopIntent = Intent(this, PomodoroTimerService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val sessionEmoji = when (sessionType) {
            "WORK" -> "🍅"
            "SHORT_BREAK" -> "☕"
            "LONG_BREAK" -> "🎉"
            else -> "⏱️"
        }
        
        val sessionName = when (sessionType) {
            "WORK" -> "Trabajando"
            "SHORT_BREAK" -> "Descanso Corto"
            "LONG_BREAK" -> "Descanso Largo"
            else -> "Pomodoro"
        }
        
        val timeText = formatTime(timeLeftInSeconds)
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$sessionEmoji $sessionName")
            .setContentText(timeText)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setShowWhen(false)
            .setWhen(0)
            .setUsesChronometer(false)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setLocalOnly(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(
                if (isRunning) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isRunning) "Pausar" else "Reanudar",
                pausePendingIntent
            )
            .addAction(
                android.R.drawable.ic_delete,
                "Detener",
                stopPendingIntent
            )
            .build()
    }
    
    private fun updateTimerNotification() {
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notification = createTimerNotification()
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            android.util.Log.e("PomodoroTimer", "Error updating notification: ${e.message}")
        }
    }
    
    private fun showCompletionNotification() {
        val sessionEmoji = when (sessionType) {
            "WORK" -> "🍅"
            "SHORT_BREAK" -> "☕"
            "LONG_BREAK" -> "🎉"
            else -> "✅"
        }
        
        val sessionName = when (sessionType) {
            "WORK" -> "Sesión de trabajo"
            "SHORT_BREAK" -> "Descanso corto"
            "LONG_BREAK" -> "Descanso largo"
            else -> "Sesión"
        }
        
        val nextSession = when (sessionType) {
            "WORK" -> "Es hora de descansar"
            else -> "Listo para trabajar"
        }
        
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$sessionEmoji $sessionName completada!")
            .setContentText(nextSession)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID + 1, notification)
    }
    
    private fun broadcastUpdate() {
        val intent = Intent(BROADCAST_ACTION).apply {
            // Hacer el broadcast explícito para Android 8+
            setPackage(packageName)
            putExtra(EXTRA_TIME_LEFT, timeLeftInSeconds)
            putExtra(EXTRA_IS_RUNNING, isRunning)
            putExtra(EXTRA_IS_COMPLETE, false)
        }
        sendBroadcast(intent)
        android.util.Log.d("PomodoroTimer", "Broadcast sent: action=$BROADCAST_ACTION, time=$timeLeftInSeconds, package=$packageName")
        
        // Actualizar widget
        updateWidget()
    }
    
    private fun broadcastComplete() {
        val intent = Intent(BROADCAST_ACTION).apply {
            setPackage(packageName)
            putExtra(EXTRA_TIME_LEFT, 0)
            putExtra(EXTRA_IS_RUNNING, false)
            putExtra(EXTRA_IS_COMPLETE, true)
        }
        sendBroadcast(intent)
    }
    
    private fun updateWidget() {
        val timeText = formatTime(timeLeftInSeconds)
        val sessionName = when (sessionType) {
            "WORK" -> "🍅 Trabajo"
            "SHORT_BREAK" -> "☕ Descanso"
            "LONG_BREAK" -> "🎉 Descanso Largo"
            else -> "Pomodoro"
        }
        
        // TODO: Get actual pomodoros completed today from database
        val pomodorosToday = 0
        
        PomodoroWidget.updateWidget(
            context = this,
            timeLeft = timeText,
            sessionType = sessionName,
            isRunning = isRunning,
            pomodorosToday = pomodorosToday
        )
    }
    
    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Temporizador Pomodoro",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Muestra el temporizador Pomodoro en ejecución"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
                enableLights(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        serviceScope.cancel()
    }
}
