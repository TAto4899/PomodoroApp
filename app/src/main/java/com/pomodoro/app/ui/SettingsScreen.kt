package com.pomodoro.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.app.data.Settings
import com.pomodoro.app.focus.FocusModeManager
import com.pomodoro.app.sound.SoundManager
import com.pomodoro.app.ui.timer.TimerStyle
import com.pomodoro.app.ui.timer.TimerStyleSelector
import com.pomodoro.app.ui.timer.getStyleName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    onSettingsChange: (Settings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusModeManager = remember { FocusModeManager(context) }
    val soundManager = remember { SoundManager(context) }
    
    var workDuration by remember { mutableStateOf(settings.workDuration) }
    var shortBreak by remember { mutableStateOf(settings.shortBreakDuration) }
    var longBreak by remember { mutableStateOf(settings.longBreakDuration) }
    var soundEnabled by remember { mutableStateOf(settings.soundEnabled) }
    var vibrationEnabled by remember { mutableStateOf(settings.vibrationEnabled) }
    var darkMode by remember { mutableStateOf(settings.darkMode) }
    var autoStartBreaks by remember { mutableStateOf(settings.autoStartBreaks) }
    var autoStartWork by remember { mutableStateOf(settings.autoStartWork) }
    var autoEnableDnd by remember { mutableStateOf(settings.autoEnableDnd) }
    var timerStyle by remember { mutableStateOf(settings.timerStyle) }
    var showSoundPicker by remember { mutableStateOf(false) }
    var soundTypeToSelect by remember { mutableStateOf<SoundManager.SoundType?>(null) }
    var showStyleSelector by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        onSettingsChange(
                            Settings(
                                workDuration = workDuration,
                                shortBreakDuration = shortBreak,
                                longBreakDuration = longBreak,
                                soundEnabled = soundEnabled,
                                vibrationEnabled = vibrationEnabled,
                                darkMode = darkMode,
                                autoStartBreaks = autoStartBreaks,
                                autoStartWork = autoStartWork,
                                autoEnableDnd = autoEnableDnd,
                                workCompleteSoundUri = settings.workCompleteSoundUri,
                                breakCompleteSoundUri = settings.breakCompleteSoundUri,
                                timerStyle = timerStyle
                            )
                        )
                        onBack()
                    }) {
                        Text("Guardar")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Duración de Sesiones", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Trabajo (minutos)")
                        Slider(
                            value = workDuration.toFloat(),
                            onValueChange = { workDuration = it.toInt() },
                            valueRange = 1f..60f,
                            steps = 58
                        )
                        Text("$workDuration min", modifier = Modifier.align(Alignment.End))
                    }
                }
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Descanso Corto (minutos)")
                        Slider(
                            value = shortBreak.toFloat(),
                            onValueChange = { shortBreak = it.toInt() },
                            valueRange = 1f..30f,
                            steps = 28
                        )
                        Text("$shortBreak min", modifier = Modifier.align(Alignment.End))
                    }
                }
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Descanso Largo (minutos)")
                        Slider(
                            value = longBreak.toFloat(),
                            onValueChange = { longBreak = it.toInt() },
                            valueRange = 5f..60f,
                            steps = 54
                        )
                        Text("$longBreak min", modifier = Modifier.align(Alignment.End))
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Notificaciones", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sonido")
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { soundEnabled = it }
                        )
                    }
                }
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibración")
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = { vibrationEnabled = it }
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Apariencia", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Modo Oscuro")
                        Switch(
                            checked = darkMode,
                            onCheckedChange = { darkMode = it }
                        )
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStyleSelector = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estilo de Temporizador")
                            Text(
                                getStyleName(TimerStyle.valueOf(timerStyle)),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.ArrowForward, "Cambiar estilo")
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Auto-inicio", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Iniciar descansos automáticamente")
                            Text(
                                "Comienza el descanso al finalizar trabajo",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoStartBreaks,
                            onCheckedChange = { autoStartBreaks = it }
                        )
                    }
                }
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Iniciar trabajo automáticamente")
                            Text(
                                "Comienza el trabajo al finalizar descanso",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoStartWork,
                            onCheckedChange = { autoStartWork = it }
                        )
                    }
                }
            }
            
            // Modo No Molestar
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Concentración", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column {
                                    Text("Modo No Molestar Automático")
                                    Text(
                                        "Activa DND durante sesiones de trabajo",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = autoEnableDnd,
                                onCheckedChange = { enabled ->
                                    if (enabled && !focusModeManager.isDndPermissionGranted()) {
                                        focusModeManager.requestDndPermission()
                                    } else {
                                        autoEnableDnd = enabled
                                    }
                                }
                            )
                        }
                        
                        if (autoEnableDnd && !focusModeManager.isDndPermissionGranted()) {
                            Text(
                                "⚠️ Se requiere permiso para acceder a No Molestar",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            TextButton(
                                onClick = { focusModeManager.requestDndPermission() }
                            ) {
                                Text("Otorgar permiso")
                            }
                        }
                    }
                }
            }
            
            // Sonidos Personalizados
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Sonidos", fontSize = 20.sp)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    soundTypeToSelect = SoundManager.SoundType.WORK_COMPLETE
                                    showSoundPicker = true
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column {
                                    Text("Sonido - Trabajo Completado")
                                    Text(
                                        settings.workCompleteSoundUri?.let { "Personalizado" } ?: "Predeterminado",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Cambiar",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    soundTypeToSelect = SoundManager.SoundType.BREAK_COMPLETE
                                    showSoundPicker = true
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column {
                                    Text("Sonido - Descanso Completado")
                                    Text(
                                        settings.breakCompleteSoundUri?.let { "Personalizado" } ?: "Predeterminado",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Cambiar",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        
                        if (soundEnabled) {
                            TextButton(
                                onClick = {
                                    soundManager.playSound(
                                        SoundManager.SoundType.WORK_COMPLETE,
                                        settings.workCompleteSoundUri
                                    )
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("🔊 Probar sonido")
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Diálogo de selección de sonido
    if (showSoundPicker && soundTypeToSelect != null) {
        AlertDialog(
            onDismissRequest = { showSoundPicker = false },
            title = { Text("Seleccionar Sonido") },
            text = {
                Column {
                    Text("Esta función permite seleccionar sonidos personalizados del sistema.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Por ahora, se usará el sonido de notificación predeterminado.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "En una versión futura podrás elegir entre todos los sonidos disponibles.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSoundPicker = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Diálogo selector de estilo de temporizador
    if (showStyleSelector) {
        TimerStyleSelector(
            currentStyle = TimerStyle.valueOf(timerStyle),
            onStyleSelected = { style ->
                timerStyle = style.name
                showStyleSelector = false
            },
            onDismiss = { showStyleSelector = false }
        )
    }
}
