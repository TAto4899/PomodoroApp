package com.pomodoro.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.app.data.Tree
import com.pomodoro.app.data.TreeType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeForestScreen(
    trees: List<Tree>,
    onBack: () -> Unit
) {
    var filterAlive by remember { mutableStateOf<Boolean?>(null) }
    var selectedTree by remember { mutableStateOf<Tree?>(null) }
    
    val filteredTrees = when (filterAlive) {
        true -> trees.filter { it.isAlive }
        false -> trees.filter { !it.isAlive }
        null -> trees
    }
    
    val aliveCount = trees.count { it.isAlive }
    val deadCount = trees.count { !it.isAlive }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🌳 Mi Bosque") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Stats Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$aliveCount",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("🌲 Vivos", fontSize = 12.sp)
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$deadCount",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text("💀 Muertos", fontSize = 12.sp)
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${trees.size}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("📊 Total", fontSize = 12.sp)
                        }
                    }
                }
            }
            
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterAlive == null,
                    onClick = { filterAlive = null },
                    label = { Text("Todos") }
                )
                FilterChip(
                    selected = filterAlive == true,
                    onClick = { filterAlive = true },
                    label = { Text("Vivos") }
                )
                FilterChip(
                    selected = filterAlive == false,
                    onClick = { filterAlive = false },
                    label = { Text("Muertos") }
                )
            }
            
            // Trees Grid
            if (filteredTrees.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🌱",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (trees.isEmpty()) {
                                "¡Planta tu primer árbol\ncompletando un pomodoro!"
                            } else {
                                "No hay árboles con este filtro"
                            },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTrees) { tree ->
                        TreeItem(
                            tree = tree,
                            onClick = { selectedTree = tree }
                        )
                    }
                }
            }
        }
    }
    
    // Tree Detail Dialog
    selectedTree?.let { tree ->
        TreeDetailDialog(
            tree = tree,
            onDismiss = { selectedTree = null }
        )
    }
}

@Composable
fun TreeItem(
    tree: Tree,
    onClick: () -> Unit
) {
    val treeType = try {
        TreeType.valueOf(tree.treeType)
    } catch (e: Exception) {
        TreeType.SEEDLING
    }
    
    Box(
        modifier = Modifier
            .size(64.dp)
            .clickable(onClick = onClick)
            .alpha(if (tree.isAlive) 1f else 0.3f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (tree.isAlive) treeType.emoji else "💀",
            fontSize = 40.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeDetailDialog(
    tree: Tree,
    onDismiss: () -> Unit
) {
    val treeType = try {
        TreeType.valueOf(tree.treeType)
    } catch (e: Exception) {
        TreeType.SEEDLING
    }
    
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val plantedDate = dateFormat.format(Date(tree.plantedAt))
    val completedDate = if (tree.completedAt > 0) {
        dateFormat.format(Date(tree.completedAt))
    } else {
        "No completado"
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Text(
                text = if (tree.isAlive) treeType.emoji else "💀",
                fontSize = 48.sp
            )
        },
        title = {
            Text(
                text = if (tree.isAlive) treeType.displayName else "Árbol Muerto",
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                DetailRow("Estado", if (tree.isAlive) "✅ Vivo" else "💀 Muerto")
                DetailRow("Plantado", plantedDate)
                DetailRow("Completado", completedDate)
                DetailRow("Duración", "${tree.durationMinutes} min")
                DetailRow("Tipo sesión", tree.sessionType)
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
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = value,
            fontSize = 14.sp
        )
    }
}
