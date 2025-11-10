package com.pomodoro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trees")
data class Tree(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plantedAt: Long, // Timestamp cuando se plantó
    val completedAt: Long = 0, // 0 si murió, timestamp si completó
    val treeType: String, // Tipo de árbol: OAK, PINE, CHERRY, etc.
    val durationMinutes: Int, // Duración del pomodoro
    val isAlive: Boolean = true, // false si abandonó el pomodoro
    val sessionType: String = "WORK"
)

// Tipos de árboles disponibles
enum class TreeType(val displayName: String, val emoji: String, val minPomodoros: Int) {
    SEEDLING("Semilla", "🌱", 0),
    SPROUT("Brote", "🌿", 1),
    SMALL_TREE("Árbol Pequeño", "🌳", 5),
    TREE("Árbol", "🌲", 10),
    BIG_TREE("Árbol Grande", "🎄", 25),
    CHERRY("Cerezo", "🌸", 50),
    PALM("Palmera", "🌴", 100),
    CACTUS("Cactus", "🌵", 150),
    LEGENDARY("Árbol Legendario", "🌺", 200)
}
