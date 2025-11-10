package com.pomodoro.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pomodoro.app.data.*
import com.pomodoro.app.notification.NotificationHelper
import com.pomodoro.app.service.PomodoroTimerService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SessionType {
    WORK, SHORT_BREAK, LONG_BREAK
}

data class PomodoroUiState(
    val timeLeftInSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val sessionType: SessionType = SessionType.WORK,
    val pomodorosCompleted: Int = 0,
    val workDuration: Int = 25 * 60,
    val shortBreakDuration: Int = 5 * 60,
    val longBreakDuration: Int = 15 * 60,
    val settings: Settings = Settings(),
    val tasks: List<Task> = emptyList(),
    val selectedTask: Task? = null
)

class PomodoroViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val database = PomodoroDatabase.getDatabase(application)
    private val repository = PomodoroRepository(database.pomodoroDao())
    private val notificationHelper = NotificationHelper(application)
    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()
    
    private var timerJob: Job? = null
    
    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val timeLeft = intent?.getIntExtra(PomodoroTimerService.EXTRA_TIME_LEFT, 0) ?: 0
            val isRunning = intent?.getBooleanExtra(PomodoroTimerService.EXTRA_IS_RUNNING, false) ?: false
            val isComplete = intent?.getBooleanExtra(PomodoroTimerService.EXTRA_IS_COMPLETE, false) ?: false
            
            // Log para debug
            android.util.Log.d("PomodoroViewModel", "Received broadcast: time=$timeLeft, running=$isRunning")
            
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(
                    timeLeftInSeconds = timeLeft,
                    isRunning = isRunning
                )
                
                if (isComplete) {
                    onTimerComplete()
                }
            }
        }
    }
    
    val weekSessions: StateFlow<List<PomodoroSession>> = repository.getWeekSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val allSessions: StateFlow<List<PomodoroSession>> = repository.getAllSessionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val achievements: StateFlow<List<Achievement>> = repository.getAllAchievements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val trees: StateFlow<List<Tree>> = repository.getAllTrees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val treeManager = com.pomodoro.app.tree.TreeManager(repository)
    private var currentTreeId: Long? = null
    
    init {
        loadSettings()
        loadTasks()
        loadTodayPomodoros()
        registerTimerReceiver()
        initializeAchievements()
    }
    
    private fun initializeAchievements() {
        viewModelScope.launch {
            val achievementManager = com.pomodoro.app.achievements.AchievementManager(repository)
            achievementManager.initializeAchievements()
        }
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            repository.getSettings().collect { settings ->
                settings?.let {
                    _uiState.value = _uiState.value.copy(
                        settings = it,
                        workDuration = it.workDuration * 60,
                        shortBreakDuration = it.shortBreakDuration * 60,
                        longBreakDuration = it.longBreakDuration * 60
                    )
                    if (_uiState.value.sessionType == SessionType.WORK) {
                        _uiState.value = _uiState.value.copy(
                            timeLeftInSeconds = it.workDuration * 60
                        )
                    }
                }
            }
        }
    }
    
    private fun loadTasks() {
        viewModelScope.launch {
            repository.getAllActiveTasks().collect { tasks ->
                _uiState.value = _uiState.value.copy(tasks = tasks)
            }
        }
    }
    
    private fun loadTodayPomodoros() {
        viewModelScope.launch {
            repository.getTodayPomodoros().collect { count ->
                _uiState.value = _uiState.value.copy(pomodorosCompleted = count)
            }
        }
    }
    
    fun addTask(name: String, color: Int) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    name = name,
                    color = color,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
    
    fun selectTask(task: Task?) {
        _uiState.value = _uiState.value.copy(selectedTask = task)
    }
    
    fun saveSettings(settings: Settings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
        }
    }
    
    fun toggleTimer() {
        val currentState = _uiState.value
        android.util.Log.d("PomodoroViewModel", "toggleTimer: isRunning=${currentState.isRunning}, timeLeft=${currentState.timeLeftInSeconds}")
        
        if (currentState.isRunning) {
            android.util.Log.d("PomodoroViewModel", "Pausing timer")
            pauseTimer()
        } else {
            // Si el timer está en 0 o es la primera vez, reiniciar
            if (currentState.timeLeftInSeconds == 0) {
                android.util.Log.d("PomodoroViewModel", "Resetting timer to initial value")
                resetTimer()
            }
            android.util.Log.d("PomodoroViewModel", "Starting/Resuming timer")
            resumeOrStartTimer()
        }
    }
    
    private fun registerTimerReceiver() {
        try {
            val filter = IntentFilter("com.pomodoro.app.TIMER_UPDATE")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(timerReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(timerReceiver, filter)
            }
            android.util.Log.d("PomodoroViewModel", "BroadcastReceiver registered successfully")
        } catch (e: Exception) {
            android.util.Log.e("PomodoroViewModel", "Failed to register receiver: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun resumeOrStartTimer() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(isRunning = true)
        
        // Plantar árbol solo si es sesión de trabajo y no hay árbol actual
        if (currentState.sessionType == SessionType.WORK && currentTreeId == null) {
            viewModelScope.launch {
                try {
                    val durationMinutes = currentState.workDuration
                    currentTreeId = treeManager.plantTree(durationMinutes)
                    android.util.Log.d("PomodoroViewModel", "Tree planted with id: $currentTreeId")
                } catch (e: Exception) {
                    android.util.Log.e("PomodoroViewModel", "Error planting tree: ${e.message}")
                }
            }
        }
        
        val intent = Intent(context, PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_START
            putExtra(PomodoroTimerService.EXTRA_TIME_SECONDS, currentState.timeLeftInSeconds)
            putExtra(PomodoroTimerService.EXTRA_SESSION_TYPE, currentState.sessionType.name)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
    
    private fun pauseTimer() {
        _uiState.value = _uiState.value.copy(isRunning = false)
        
        val intent = Intent(context, PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_PAUSE
        }
        context.startService(intent)
    }
    
    fun resetTimer() {
        val intent = Intent(context, PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_STOP
        }
        context.startService(intent)
        
        // Si hay un árbol y es sesión de trabajo, matarlo
        currentTreeId?.let { treeId ->
            if (_uiState.value.sessionType == SessionType.WORK && _uiState.value.timeLeftInSeconds > 0) {
                viewModelScope.launch {
                    try {
                        treeManager.killTree(treeId)
                        android.util.Log.d("PomodoroViewModel", "Tree killed (abandoned)")
                    } catch (e: Exception) {
                        android.util.Log.e("PomodoroViewModel", "Error killing tree: ${e.message}")
                    }
                }
            }
            currentTreeId = null
        }
        
        val duration = when (_uiState.value.sessionType) {
            SessionType.WORK -> _uiState.value.workDuration
            SessionType.SHORT_BREAK -> _uiState.value.shortBreakDuration
            SessionType.LONG_BREAK -> _uiState.value.longBreakDuration
        }
        _uiState.value = _uiState.value.copy(
            timeLeftInSeconds = duration,
            isRunning = false
        )
    }
    
    private fun onTimerComplete() {
        val currentState = _uiState.value
        
        viewModelScope.launch {
            repository.insertSession(
                PomodoroSession(
                    date = System.currentTimeMillis(),
                    sessionType = currentState.sessionType.name,
                    durationMinutes = when (currentState.sessionType) {
                        SessionType.WORK -> currentState.settings.workDuration
                        SessionType.SHORT_BREAK -> currentState.settings.shortBreakDuration
                        SessionType.LONG_BREAK -> currentState.settings.longBreakDuration
                    },
                    completed = true,
                    taskLabel = currentState.selectedTask?.name
                )
            )
            
            // Verificar logros si fue una sesión de trabajo
            if (currentState.sessionType == SessionType.WORK) {
                checkAchievements()
                
                // Completar árbol si existe
                currentTreeId?.let { treeId ->
                    try {
                        treeManager.completeTree(treeId)
                        android.util.Log.d("PomodoroViewModel", "Tree completed successfully")
                    } catch (e: Exception) {
                        android.util.Log.e("PomodoroViewModel", "Error completing tree: ${e.message}")
                    }
                    currentTreeId = null
                }
            }
        }
        
        when (currentState.sessionType) {
            SessionType.WORK -> {
                val nextSession = if ((currentState.pomodorosCompleted + 1) % 4 == 0) {
                    SessionType.LONG_BREAK
                } else {
                    SessionType.SHORT_BREAK
                }
                
                notificationHelper.showSessionCompleteNotification(
                    currentState.sessionType.name,
                    nextSession.name
                )
                
                _uiState.value = currentState.copy(
                    sessionType = nextSession,
                    timeLeftInSeconds = if (nextSession == SessionType.LONG_BREAK) 
                        currentState.longBreakDuration else currentState.shortBreakDuration,
                    isRunning = currentState.settings.autoStartBreaks
                )
                
                if (currentState.settings.autoStartBreaks) {
                    resumeOrStartTimer()
                }
            }
            SessionType.SHORT_BREAK, SessionType.LONG_BREAK -> {
                notificationHelper.showSessionCompleteNotification(
                    currentState.sessionType.name,
                    SessionType.WORK.name
                )
                
                _uiState.value = currentState.copy(
                    sessionType = SessionType.WORK,
                    timeLeftInSeconds = currentState.workDuration,
                    isRunning = currentState.settings.autoStartWork
                )
                
                if (currentState.settings.autoStartWork) {
                    resumeOrStartTimer()
                }
            }
        }
    }
    
    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }
    
    fun exportStatistics() {
        viewModelScope.launch {
            try {
                val exporter = com.pomodoro.app.export.StatisticsExporter(context)
                val sessions = repository.getAllSessions().first()
                val file = exporter.exportToCSV(sessions)
                exporter.shareCSVFile(file)
            } catch (e: Exception) {
                android.util.Log.e("PomodoroViewModel", "Error exporting statistics: ${e.message}")
            }
        }
    }
    
    private suspend fun checkAchievements() {
        try {
            val achievementManager = com.pomodoro.app.achievements.AchievementManager(repository)
            val totalPomodoros = repository.getTotalCompletedPomodoros()
            // TODO: Implementar cálculo de racha
            val currentStreak = 0
            achievementManager.checkAndUnlockAchievements(totalPomodoros, currentStreak)
        } catch (e: Exception) {
            android.util.Log.e("PomodoroViewModel", "Error checking achievements: ${e.message}")
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        try {
            context.unregisterReceiver(timerReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        timerJob?.cancel()
    }
}
