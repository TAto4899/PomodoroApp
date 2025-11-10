package com.pomodoro.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pomodoro.app.ui.DashboardScreen
import com.pomodoro.app.ui.SettingsScreen
import com.pomodoro.app.ui.StatisticsScreen
import com.pomodoro.app.ui.TasksScreen
import com.pomodoro.app.ui.timer.*

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Permission granted or denied
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        setContent {
            PomodoroApp()
        }
    }
}

@Composable
fun PomodoroApp() {
    val viewModel: PomodoroViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    PomodoroTheme(darkTheme = uiState.settings.darkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Timer) }
            
            when (currentScreen) {
                Screen.Timer -> PomodoroScreen(
                    viewModel = viewModel,
                    onNavigateToStats = { currentScreen = Screen.Statistics },
                    onNavigateToSettings = { currentScreen = Screen.Settings },
                    onNavigateToTasks = { currentScreen = Screen.Tasks },
                    onNavigateToAchievements = { currentScreen = Screen.Achievements },
                    onNavigateToForest = { currentScreen = Screen.Forest },
                    onNavigateToDashboard = { currentScreen = Screen.Dashboard }
                )
                Screen.Statistics -> {
                    val sessions by viewModel.weekSessions.collectAsState()
                    StatisticsScreen(
                        sessions = sessions,
                        onBack = { currentScreen = Screen.Timer },
                        onExport = { viewModel.exportStatistics() }
                    )
                }
                Screen.Settings -> SettingsScreen(
                    settings = uiState.settings,
                    onSettingsChange = { viewModel.saveSettings(it) },
                    onBack = { currentScreen = Screen.Timer }
                )
                Screen.Tasks -> TasksScreen(
                    tasks = uiState.tasks,
                    onAddTask = { name, color -> viewModel.addTask(name, color) },
                    onBack = { currentScreen = Screen.Timer }
                )
                Screen.Achievements -> {
                    com.pomodoro.app.ui.AchievementsScreen(
                        achievementsFlow = viewModel.achievements,
                        onBack = { currentScreen = Screen.Timer }
                    )
                }
                Screen.Forest -> {
                    val trees by viewModel.trees.collectAsState()
                    com.pomodoro.app.ui.TreeForestScreen(
                        trees = trees,
                        onBack = { currentScreen = Screen.Timer }
                    )
                }
                Screen.Dashboard -> {
                    val sessions by viewModel.allSessions.collectAsState()
                    DashboardScreen(
                        sessions = sessions,
                        onBack = { currentScreen = Screen.Timer }
                    )
                }
            }
        }
    }
}

sealed class Screen {
    object Timer : Screen()
    object Statistics : Screen()
    object Settings : Screen()
    object Tasks : Screen()
    object Achievements : Screen()
    object Forest : Screen()
    object Dashboard : Screen()
}

@Composable
fun PomodoroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel,
    onNavigateToStats: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToForest: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showTaskMenu by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pomodoro Timer") },
                actions = {
                    IconButton(onClick = onNavigateToForest) {
                        Text("🌳", fontSize = 20.sp)
                    }
                    IconButton(onClick = onNavigateToDashboard) {
                        Icon(Icons.Default.DateRange, "Dashboard")
                    }
                    IconButton(onClick = onNavigateToAchievements) {
                        Icon(Icons.Default.Star, "Logros")
                    }
                    IconButton(onClick = onNavigateToStats) {
                        Icon(Icons.Default.Info, "Estadísticas")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Configuración")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.tasks.isNotEmpty()) {
                        Text("Tarea: ${uiState.selectedTask?.name ?: "Ninguna"}")
                        IconButton(onClick = { showTaskMenu = true }) {
                            Icon(Icons.Default.ArrowDropDown, "Seleccionar tarea")
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    
                    // Botón de reset siempre visible
                    IconButton(onClick = { viewModel.resetTimer() }) {
                        Icon(Icons.Default.Refresh, "Reiniciar")
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToTasks) {
                Icon(Icons.Default.List, "Tareas")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Determinar el total de segundos según el tipo de sesión
            val totalSeconds = when (uiState.sessionType) {
                SessionType.WORK -> uiState.settings.workDuration * 60
                SessionType.SHORT_BREAK -> uiState.settings.shortBreakDuration * 60
                SessionType.LONG_BREAK -> uiState.settings.longBreakDuration * 60
            }
            
            // Crear datos para el temporizador
            val timerData = TimerDisplayData(
                timeText = formatTime(uiState.timeLeftInSeconds),
                totalSeconds = totalSeconds,
                remainingSeconds = uiState.timeLeftInSeconds,
                sessionType = when (uiState.sessionType) {
                    SessionType.WORK -> "WORK"
                    SessionType.SHORT_BREAK -> "SHORT_BREAK"
                    SessionType.LONG_BREAK -> "LONG_BREAK"
                },
                isRunning = uiState.isRunning
            )
            
            // Mostrar el temporizador según el estilo seleccionado
            val selectedStyle = try {
                TimerStyle.valueOf(uiState.settings.timerStyle)
            } catch (e: Exception) {
                TimerStyle.CIRCLE_PROGRESS
            }
            
            when (selectedStyle) {
                TimerStyle.CIRCLE_PROGRESS -> CircleProgressTimer(
                    data = timerData,
                    onToggleTimer = { viewModel.toggleTimer() }
                )
                TimerStyle.MINIMALIST -> MinimalistTimer(
                    data = timerData,
                    onToggleTimer = { viewModel.toggleTimer() }
                )
                TimerStyle.LINEAR_BAR -> LinearBarTimer(
                    data = timerData,
                    onToggleTimer = { viewModel.toggleTimer() }
                )
                TimerStyle.PHYSICAL_TOMATO -> PhysicalTomatoTimer(
                    data = timerData,
                    onToggleTimer = { viewModel.toggleTimer() }
                )
                TimerStyle.GAMIFIED -> {
                    val progress = if (totalSeconds > 0) {
                        (totalSeconds - uiState.timeLeftInSeconds).toFloat() / totalSeconds
                    } else 0f
                    GamifiedTimer(
                        data = timerData,
                        onToggleTimer = { viewModel.toggleTimer() },
                        treeGrowthLevel = progress
                    )
                }
                TimerStyle.AMBIENT -> AmbientTimer(
                    data = timerData,
                    onToggleTimer = { viewModel.toggleTimer() }
                )
            }
            
            // Los estilos ya tienen sus propios controles integrados,
            // el reset está en la bottomBar
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Pomodoros Completed
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Pomodoros Completados Hoy",
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${uiState.pomodorosCompleted}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            if (uiState.selectedTask != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(uiState.selectedTask!!.name)
                    }
                }
            }
        }
        
        if (showTaskMenu) {
            TaskSelectionDialog(
                tasks = uiState.tasks,
                selectedTask = uiState.selectedTask,
                onTaskSelected = { 
                    viewModel.selectTask(it)
                    showTaskMenu = false
                },
                onDismiss = { showTaskMenu = false }
            )
        }
    }
}

@Composable
fun TaskSelectionDialog(
    tasks: List<com.pomodoro.app.data.Task>,
    selectedTask: com.pomodoro.app.data.Task?,
    onTaskSelected: (com.pomodoro.app.data.Task?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar Tarea") },
        text = {
            Column {
                TextButton(
                    onClick = { onTaskSelected(null) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sin tarea", modifier = Modifier.fillMaxWidth())
                }
                
                tasks.forEach { task ->
                    TextButton(
                        onClick = { onTaskSelected(task) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color(task.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(task.name)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}
