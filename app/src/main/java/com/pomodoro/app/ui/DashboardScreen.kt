package com.pomodoro.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.app.data.PomodoroSession
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    sessions: List<PomodoroSession>,
    onBack: () -> Unit
) {
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis
    
    // Calcular estadísticas
    val todaySessions = sessions.filter { 
        isSameDay(it.date, today) && it.completed 
    }
    val weekSessions = sessions.filter {
        it.date >= today - (7 * 24 * 60 * 60 * 1000) && it.completed
    }
    
    val totalPomodoros = todaySessions.count { it.sessionType == "WORK" }
    val totalMinutes = todaySessions.sumOf { it.durationMinutes }
    val weeklyPomodoros = weekSessions.count { it.sessionType == "WORK" }
    
    // Distribución de tiempo
    val workMinutes = weekSessions.filter { it.sessionType == "WORK" }.sumOf { it.durationMinutes }
    val breakMinutes = weekSessions.filter { it.sessionType != "WORK" }.sumOf { it.durationMinutes }
    
    // Análisis por hora
    val sessionsByHour = analyzeByHour(sessions)
    
    // Calendario mensual
    val calendarData = generateMonthCalendar(sessions)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Avanzado") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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
            // Métricas rápidas
            item {
                Text(
                    "Resumen de Hoy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickMetricCard(
                        title = "Pomodoros",
                        value = totalPomodoros.toString(),
                        icon = "🍅",
                        modifier = Modifier.weight(1f)
                    )
                    QuickMetricCard(
                        title = "Minutos",
                        value = totalMinutes.toString(),
                        icon = "⏱️",
                        modifier = Modifier.weight(1f)
                    )
                    QuickMetricCard(
                        title = "Semanal",
                        value = weeklyPomodoros.toString(),
                        icon = "📅",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Gráfico circular - Distribución de tiempo
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Distribución de Tiempo (Semanal)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PieChart(
                            workMinutes = workMinutes,
                            breakMinutes = breakMinutes,
                            modifier = Modifier
                                .size(200.dp)
                                .padding(16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendItem(
                                color = Color(0xFFE74C3C),
                                label = "Trabajo",
                                value = "$workMinutes min"
                            )
                            LegendItem(
                                color = Color(0xFF2ECC71),
                                label = "Descansos",
                                value = "$breakMinutes min"
                            )
                        }
                    }
                }
            }
            
            // Gráfico de barras - Productividad por hora
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Productividad por Hora",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (sessionsByHour.isNotEmpty()) {
                            HourlyBarChart(
                                data = sessionsByHour,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        } else {
                            Text(
                                "No hay datos suficientes aún",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
            
            // Calendario mensual con heatmap
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Calendario de Actividad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MonthCalendarHeatmap(
                            data = calendarData,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            // Gráfico de línea - Tendencia semanal
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Tendencia Semanal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        WeeklyTrendChart(
                            sessions = sessions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    }
                }
            }
            
            // Comparativa de semanas
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Comparativa de Semanas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                WeekComparison(sessions = sessions)
            }
        }
    }
}

@Composable
fun QuickMetricCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun PieChart(
    workMinutes: Int,
    breakMinutes: Int,
    modifier: Modifier = Modifier
) {
    val total = workMinutes + breakMinutes
    if (total == 0) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("Sin datos", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    
    val workAngle = (workMinutes.toFloat() / total) * 360f
    val breakAngle = (breakMinutes.toFloat() / total) * 360f
    
    // Animación
    val animatedWorkAngle by animateFloatAsState(
        targetValue = workAngle,
        animationSpec = tween(1000, easing = FastOutSlowInEasing), label = ""
    )
    
    Canvas(modifier = modifier) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2f
        val strokeWidth = radius * 0.3f
        val innerRadius = radius - strokeWidth
        
        // Trabajo (rojo)
        drawArc(
            color = Color(0xFFE74C3C),
            startAngle = -90f,
            sweepAngle = animatedWorkAngle,
            useCenter = false,
            topLeft = Offset(
                (size.width - canvasSize) / 2f + strokeWidth / 2f,
                (size.height - canvasSize) / 2f + strokeWidth / 2f
            ),
            size = Size(canvasSize - strokeWidth, canvasSize - strokeWidth),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Descanso (verde)
        drawArc(
            color = Color(0xFF2ECC71),
            startAngle = -90f + animatedWorkAngle,
            sweepAngle = breakAngle,
            useCenter = false,
            topLeft = Offset(
                (size.width - canvasSize) / 2f + strokeWidth / 2f,
                (size.height - canvasSize) / 2f + strokeWidth / 2f
            ),
            size = Size(canvasSize - strokeWidth, canvasSize - strokeWidth),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Círculo interior
        drawCircle(
            color = Color.White.copy(alpha = 0.1f),
            radius = innerRadius,
            center = center
        )
    }
}

@Composable
fun LegendItem(
    color: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun HourlyBarChart(
    data: Map<Int, Int>,
    modifier: Modifier = Modifier
) {
    val maxValue = data.values.maxOrNull() ?: 1
    
    Canvas(modifier = modifier.padding(16.dp)) {
        val barWidth = size.width / 24f
        val heightScale = size.height / maxValue.toFloat()
        
        data.forEach { (hour, count) ->
            val barHeight = count * heightScale
            val x = hour * barWidth
            
            // Barra
            drawRect(
                color = Color(0xFFE74C3C),
                topLeft = Offset(x + barWidth * 0.1f, size.height - barHeight),
                size = Size(barWidth * 0.8f, barHeight)
            )
            
            // Etiqueta de hora (simplificada, sin texto nativo)
            // Las etiquetas se pueden agregar más adelante si es necesario
        }
    }
}

@Composable
fun MonthCalendarHeatmap(
    data: List<CalendarDay>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Días de la semana
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEach { day ->
                Text(
                    day,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Grid de días
        data.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                week.forEach { day ->
                    CalendarDayCell(
                        day = day,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun CalendarDayCell(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    val intensity = when {
        day.pomodoros == 0 -> 0f
        day.pomodoros < 3 -> 0.3f
        day.pomodoros < 6 -> 0.6f
        else -> 1f
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFE74C3C).copy(alpha = intensity)),
        contentAlignment = Alignment.Center
    ) {
        if (day.dayOfMonth > 0) {
            Text(
                day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                color = if (intensity > 0.5f) Color.White else Color.Black
            )
        }
    }
}

@Composable
fun WeeklyTrendChart(
    sessions: List<PomodoroSession>,
    modifier: Modifier = Modifier
) {
    val weekData = calculateWeeklyTrend(sessions)
    
    Canvas(modifier = modifier.padding(16.dp)) {
        if (weekData.isEmpty()) return@Canvas
        
        val maxValue = weekData.maxOrNull() ?: 1
        val stepX = size.width / (weekData.size - 1).coerceAtLeast(1)
        val heightScale = (size.height * 0.8f) / maxValue.toFloat()
        
        // Línea de tendencia
        val path = Path().apply {
            weekData.forEachIndexed { index, value ->
                val x = index * stepX
                val y = size.height - (value * heightScale)
                
                if (index == 0) {
                    moveTo(x, y)
                } else {
                    lineTo(x, y)
                }
            }
        }
        
        drawPath(
            path = path,
            color = Color(0xFFE74C3C),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        
        // Puntos
        weekData.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - (value * heightScale)
            
            drawCircle(
                color = Color(0xFFE74C3C),
                radius = 6f,
                center = Offset(x, y)
            )
            
            drawCircle(
                color = Color.White,
                radius = 3f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun WeekComparison(
    sessions: List<PomodoroSession>
) {
    val comparison = calculateWeekComparison(sessions)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            comparison.forEach { (label, current, previous) ->
                WeekComparisonRow(
                    label = label,
                    current = current,
                    previous = previous
                )
                if (label != comparison.last().label) {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
fun WeekComparisonRow(
    label: String,
    current: Int,
    previous: Int
) {
    val change = current - previous
    val changePercent = if (previous > 0) {
        ((change.toFloat() / previous) * 100).toInt()
    } else {
        0
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Esta semana: $current",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (change >= 0) "↑" else "↓",
                fontSize = 20.sp,
                color = if (change >= 0) Color(0xFF2ECC71) else Color(0xFFE74C3C),
                fontWeight = FontWeight.Bold
            )
            Text(
                "${if (change >= 0) "+" else ""}$changePercent%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (change >= 0) Color(0xFF2ECC71) else Color(0xFFE74C3C)
            )
        }
    }
}

// Funciones auxiliares
data class CalendarDay(
    val dayOfMonth: Int,
    val pomodoros: Int
)

data class WeekComparison(
    val label: String,
    val current: Int,
    val previous: Int
)

fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

fun analyzeByHour(sessions: List<PomodoroSession>): Map<Int, Int> {
    val hourCounts = mutableMapOf<Int, Int>()
    sessions.filter { it.completed && it.sessionType == "WORK" }.forEach { session ->
        val cal = Calendar.getInstance().apply { timeInMillis = session.date }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        hourCounts[hour] = (hourCounts[hour] ?: 0) + 1
    }
    return hourCounts
}

fun generateMonthCalendar(sessions: List<PomodoroSession>): List<CalendarDay> {
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    calendar.set(currentYear, currentMonth, 1)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val days = mutableListOf<CalendarDay>()
    
    for (day in 1..daysInMonth) {
        calendar.set(currentYear, currentMonth, day)
        val dayTimestamp = calendar.timeInMillis
        
        val pomodoros = sessions.count { session ->
            isSameDay(session.date, dayTimestamp) && 
            session.completed && 
            session.sessionType == "WORK"
        }
        
        days.add(CalendarDay(day, pomodoros))
    }
    
    return days
}

fun calculateWeeklyTrend(sessions: List<PomodoroSession>): List<Int> {
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis
    
    return (6 downTo 0).map { daysAgo ->
        val dayTimestamp = today - (daysAgo * 24 * 60 * 60 * 1000)
        sessions.count { session ->
            isSameDay(session.date, dayTimestamp) && 
            session.completed && 
            session.sessionType == "WORK"
        }
    }
}

fun calculateWeekComparison(sessions: List<PomodoroSession>): List<WeekComparison> {
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis
    
    val thisWeekStart = today - (6 * 24 * 60 * 60 * 1000)
    val lastWeekStart = thisWeekStart - (7 * 24 * 60 * 60 * 1000)
    
    val thisWeek = sessions.filter { 
        it.date >= thisWeekStart && it.completed && it.sessionType == "WORK"
    }
    val lastWeek = sessions.filter {
        it.date >= lastWeekStart && it.date < thisWeekStart && it.completed && it.sessionType == "WORK"
    }
    
    return listOf(
        WeekComparison("Pomodoros", thisWeek.size, lastWeek.size),
        WeekComparison("Minutos", thisWeek.sumOf { it.durationMinutes }, lastWeek.sumOf { it.durationMinutes }),
        WeekComparison("Promedio diario", thisWeek.size / 7, lastWeek.size / 7)
    )
}
