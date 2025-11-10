package com.pomodoro.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.app.data.TreeType

@Composable
fun GrowingTreeView(
    timeElapsedSeconds: Int,
    totalTimeSeconds: Int,
    isRunning: Boolean
) {
    val progress = if (totalTimeSeconds > 0) {
        val calculated = timeElapsedSeconds.toFloat() / totalTimeSeconds
        calculated.coerceIn(0f, 1f)
    } else {
        0f
    }
    
    android.util.Log.d("GrowingTree", "elapsed=$timeElapsedSeconds, total=$totalTimeSeconds, progress=$progress")
    
    val currentStage = when {
        progress >= 0.9f -> TreeType.BIG_TREE
        progress >= 0.7f -> TreeType.TREE
        progress >= 0.5f -> TreeType.SMALL_TREE
        progress >= 0.3f -> TreeType.SPROUT
        else -> TreeType.SEEDLING
    }
    
    // Animación de crecimiento
    val scale by animateFloatAsState(
        targetValue = if (isRunning) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tree_scale"
    )
    
    // Animación de "latido" sutil
    val infiniteTransition = rememberInfiniteTransition(label = "tree_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale * if (isRunning) pulse else 1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentStage.emoji,
                fontSize = 96.sp,
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = currentStage.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Creciendo... ${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TreeCompletionAnimation(
    onAnimationComplete: () -> Unit = {}
) {
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(300)
        )
        kotlinx.coroutines.delay(1500)
        onAnimationComplete()
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🎉",
                fontSize = 64.sp,
                modifier = Modifier.scale(scale.value)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "¡Árbol Plantado!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Text(
                text = "Completaste tu pomodoro",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun TreeDeathAnimation(
    onAnimationComplete: () -> Unit = {}
) {
    val alpha = remember { Animatable(1f) }
    
    LaunchedEffect(Unit) {
        // Fade out
        alpha.animateTo(
            targetValue = 0.3f,
            animationSpec = tween(1000)
        )
        
        kotlinx.coroutines.delay(1500)
        onAnimationComplete()
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "💀",
                fontSize = 64.sp,
                modifier = Modifier.scale(alpha.value)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Árbol Muerto",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error
            )
            
            Text(
                text = "No completaste el pomodoro",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
