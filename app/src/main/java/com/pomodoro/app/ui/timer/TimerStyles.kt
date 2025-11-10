package com.pomodoro.app.ui.timer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

enum class TimerStyle {
    CIRCLE_PROGRESS,    // Círculo de progreso moderno
    MINIMALIST,         // Minimalista digital
    LINEAR_BAR,         // Barra lineal
    PHYSICAL_TOMATO,    // Tomate físico
    GAMIFIED,           // Gamificado con árbol
    AMBIENT             // Fondo ambiental
}

// Modelo para datos del temporizador
data class TimerDisplayData(
    val timeText: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val sessionType: String,
    val isRunning: Boolean
)

@Composable
fun TimerStyleSelector(
    currentStyle: TimerStyle,
    onStyleSelected: (TimerStyle) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Estilo de Temporizador") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimerStyle.values().forEach { style ->
                    StyleOption(
                        style = style,
                        isSelected = style == currentStyle,
                        onClick = { onStyleSelected(style) }
                    )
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

@Composable
fun StyleOption(
    style: TimerStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    getStyleName(style),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    getStyleDescription(style),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                getStyleEmoji(style),
                fontSize = 32.sp
            )
        }
    }
}

fun getStyleName(style: TimerStyle): String = when (style) {
    TimerStyle.CIRCLE_PROGRESS -> "Círculo de Progreso"
    TimerStyle.MINIMALIST -> "Minimalista"
    TimerStyle.LINEAR_BAR -> "Barra Lineal"
    TimerStyle.PHYSICAL_TOMATO -> "Tomate Físico"
    TimerStyle.GAMIFIED -> "Gamificado"
    TimerStyle.AMBIENT -> "Ambiental"
}

fun getStyleDescription(style: TimerStyle): String = when (style) {
    TimerStyle.CIRCLE_PROGRESS -> "Anillo moderno Material You"
    TimerStyle.MINIMALIST -> "Solo números, zen y simple"
    TimerStyle.LINEAR_BAR -> "Barra horizontal clásica"
    TimerStyle.PHYSICAL_TOMATO -> "Tomate realista 3D"
    TimerStyle.GAMIFIED -> "Integrado con árbol virtual"
    TimerStyle.AMBIENT -> "Cambio gradual de color"
}

fun getStyleEmoji(style: TimerStyle): String = when (style) {
    TimerStyle.CIRCLE_PROGRESS -> "⭕"
    TimerStyle.MINIMALIST -> "🔢"
    TimerStyle.LINEAR_BAR -> "📊"
    TimerStyle.PHYSICAL_TOMATO -> "🍅"
    TimerStyle.GAMIFIED -> "🌳"
    TimerStyle.AMBIENT -> "🌈"
}

// ============================================================================
// ESTILO 1: CÍRCULO DE PROGRESO
// ============================================================================

@Composable
fun CircleProgressTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (data.totalSeconds > 0) {
        1f - (data.remainingSeconds.toFloat() / data.totalSeconds)
    } else 0f
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300), label = ""
    )
    
    val sessionColor = getSessionColor(data.sessionType)
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Círculo de progreso
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                // Canvas para el círculo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 24.dp.toPx()
                    val radius = (size.minDimension - strokeWidth) / 2
                    val center = Offset(size.width / 2, size.height / 2)
                    
                    // Círculo de fondo
                    drawCircle(
                        color = sessionColor.copy(alpha = 0.1f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )
                    
                    // Círculo de progreso
                    drawArc(
                        color = sessionColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = Offset(
                            center.x - radius,
                            center.y - radius
                        ),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    )
                }
                
                // Tiempo en el centro
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        data.timeText,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = sessionColor
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        getSessionTypeName(data.sessionType),
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        if (data.isRunning) "Toca para pausar" else "Toca para continuar",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

// ============================================================================
// ESTILO 2: MINIMALISTA
// ============================================================================

@Composable
fun MinimalistTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionColor = getSessionColor(data.sessionType)
    
    // Animación de pulso sutil cuando está corriendo
    val pulseAlpha by rememberInfiniteTransition(label = "").animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Tiempo GRANDE
            Text(
                data.timeText,
                fontSize = 120.sp,
                fontWeight = FontWeight.Light,
                color = if (data.isRunning) 
                    sessionColor.copy(alpha = pulseAlpha) 
                else 
                    MaterialTheme.colorScheme.onBackground,
                letterSpacing = 8.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Indicador minimalista
            Box(
                modifier = Modifier
                    .size(
                        width = 60.dp,
                        height = 4.dp
                    )
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (data.isRunning) sessionColor else Color.Gray.copy(alpha = 0.3f)
                    )
            )
        }
    }
}

// ============================================================================
// ESTILO 3: BARRA LINEAL
// ============================================================================

@Composable
fun LinearBarTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (data.totalSeconds > 0) {
        data.remainingSeconds.toFloat() / data.totalSeconds
    } else 0f
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300), label = ""
    )
    
    val sessionColor = getSessionColor(data.sessionType)
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Tipo de sesión
        Text(
            getSessionTypeName(data.sessionType),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Tiempo
        Text(
            data.timeText,
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = sessionColor
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Barra de progreso
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Gray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    sessionColor.copy(alpha = 0.8f),
                                    sessionColor
                                )
                            )
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Texto de progreso
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    formatSeconds(data.totalSeconds - data.remainingSeconds),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    formatSeconds(data.totalSeconds),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            if (data.isRunning) "⏸️ Toca para pausar" else "▶️ Toca para continuar",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

// ============================================================================
// ESTILO 4: TOMATE FÍSICO (Neumórfico)
// ============================================================================

@Composable
fun PhysicalTomatoTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (data.totalSeconds > 0) {
        1f - (data.remainingSeconds.toFloat() / data.totalSeconds)
    } else 0f
    
    val rotation by rememberInfiniteTransition(label = "").animateFloat(
        initialValue = 0f,
        targetValue = if (data.isRunning) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = ""
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF5E1),
                        Color(0xFFFFE4B5)
                    )
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tomate con efecto neumórfico
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2 * 0.85f
                    
                    // Sombra externa
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.15f),
                        radius = radius,
                        center = center.copy(x = center.x + 8.dp.toPx(), y = center.y + 8.dp.toPx())
                    )
                    
                    // Tomate principal
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF6B6B),
                                Color(0xFFE74C3C),
                                Color(0xFFC0392B)
                            ),
                            center = center.copy(x = center.x - 20.dp.toPx(), y = center.y - 20.dp.toPx())
                        ),
                        radius = radius,
                        center = center
                    )
                    
                    // Highlight (brillo)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.3f),
                        radius = radius * 0.3f,
                        center = center.copy(x = center.x - radius * 0.4f, y = center.y - radius * 0.4f)
                    )
                    
                    // Progreso (arco que cubre el tomate)
                    drawArc(
                        color = Color.Black.copy(alpha = 0.3f * progress),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2)
                    )
                }
                
                // Tiempo en el tomate
                Text(
                    data.timeText,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.5f),
                            offset = Offset(2f, 2f),
                            blurRadius = 4f
                        )
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Tallo del tomate (indicador de sesión)
            Canvas(modifier = Modifier.size(60.dp, 40.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2, size.height)
                    cubicTo(
                        size.width / 4, size.height * 0.7f,
                        size.width / 3, size.height * 0.3f,
                        size.width / 2, 0f
                    )
                    cubicTo(
                        size.width * 2 / 3, size.height * 0.3f,
                        size.width * 3 / 4, size.height * 0.7f,
                        size.width / 2, size.height
                    )
                }
                drawPath(
                    path = path,
                    color = Color(0xFF2ECC71)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                getSessionTypeName(data.sessionType),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8B4513)
            )
        }
    }
}

// ============================================================================
// ESTILO 5: GAMIFICADO (con árbol)
// ============================================================================

@Composable
fun GamifiedTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    treeGrowthLevel: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    val sessionColor = getSessionColor(data.sessionType)
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF87CEEB),
                        Color(0xFF98D8C8)
                    )
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Tiempo arriba
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                )
            ) {
                Text(
                    data.timeText,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = sessionColor
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Árbol que crece (simplificado)
            SimpleTree(
                growth = treeGrowthLevel,
                modifier = Modifier.size(200.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Suelo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color(0xFF8B7355))
            )
        }
    }
}

@Composable
fun SimpleTree(growth: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val bottom = size.height
        
        // Tronco
        val trunkWidth = 20.dp.toPx()
        val trunkHeight = size.height * 0.4f * growth
        drawRect(
            color = Color(0xFF8B4513),
            topLeft = Offset(centerX - trunkWidth / 2, bottom - trunkHeight),
            size = Size(trunkWidth, trunkHeight)
        )
        
        // Copa (círculos verdes)
        if (growth > 0.3f) {
            val leafRadius = 40.dp.toPx() * growth
            val leafY = bottom - trunkHeight - leafRadius
            
            drawCircle(
                color = Color(0xFF2ECC71),
                radius = leafRadius,
                center = Offset(centerX, leafY)
            )
            
            if (growth > 0.6f) {
                drawCircle(
                    color = Color(0xFF27AE60),
                    radius = leafRadius * 0.7f,
                    center = Offset(centerX - leafRadius * 0.6f, leafY + leafRadius * 0.3f)
                )
                drawCircle(
                    color = Color(0xFF27AE60),
                    radius = leafRadius * 0.7f,
                    center = Offset(centerX + leafRadius * 0.6f, leafY + leafRadius * 0.3f)
                )
            }
        }
    }
}

// ============================================================================
// ESTILO 6: AMBIENTAL
// ============================================================================

@Composable
fun AmbientTimer(
    data: TimerDisplayData,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (data.totalSeconds > 0) {
        1f - (data.remainingSeconds.toFloat() / data.totalSeconds)
    } else 0f
    
    // Colores que cambian según el progreso
    val backgroundColor by animateColorAsState(
        targetValue = when {
            progress < 0.33f -> Color(0xFF3498DB) // Azul
            progress < 0.66f -> Color(0xFFE67E22) // Naranja
            else -> Color(0xFFE74C3C) // Rojo
        },
        animationSpec = tween(2000), label = ""
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = backgroundColor)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onToggleTimer
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tiempo con sombra
            Text(
                data.timeText,
                fontSize = 96.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                style = LocalTextStyle.current.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = Offset(4f, 4f),
                        blurRadius = 8f
                    )
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                getSessionTypeName(data.sessionType),
                fontSize = 24.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Indicador de progreso sutil
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(10) { index ->
                    Box(
                        modifier = Modifier
                            .size(
                                width = 32.dp,
                                height = 4.dp
                            )
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (index < (progress * 10).toInt())
                                    Color.White
                                else
                                    Color.White.copy(alpha = 0.3f)
                            )
                    )
                }
            }
        }
    }
}

// ============================================================================
// FUNCIONES AUXILIARES
// ============================================================================

fun getSessionColor(sessionType: String): Color = when (sessionType) {
    "WORK" -> Color(0xFFE74C3C)
    "SHORT_BREAK" -> Color(0xFF2ECC71)
    "LONG_BREAK" -> Color(0xFF3498DB)
    else -> Color(0xFF95A5A6)
}

fun getSessionTypeName(sessionType: String): String = when (sessionType) {
    "WORK" -> "Sesión de Trabajo"
    "SHORT_BREAK" -> "Descanso Corto"
    "LONG_BREAK" -> "Descanso Largo"
    else -> "Pomodoro"
}

fun formatSeconds(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
