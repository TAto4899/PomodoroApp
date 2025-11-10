package com.pomodoro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey
    val id: Int = 1, // Solo hay un registro
    val currentXP: Int = 0,
    val currentLevel: Int = 1,
    val totalPomodoros: Int = 0,
    val totalMinutes: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastPomodoroDate: Long = 0,
    val treesPlanted: Int = 0,
    val treesAlive: Int = 0
)

// Sistema de niveles
object LevelSystem {
    // XP necesaria para cada nivel (acumulativa)
    fun getXPForLevel(level: Int): Int {
        return level * 100 + (level - 1) * 50
    }
    
    // XP que da cada pomodoro
    fun getXPForPomodoro(durationMinutes: Int): Int {
        return when {
            durationMinutes >= 45 -> 50
            durationMinutes >= 25 -> 30
            durationMinutes >= 15 -> 20
            else -> 10
        }
    }
    
    // Calcular nivel basado en XP total
    fun getLevelFromXP(totalXP: Int): Int {
        var level = 1
        var xpNeeded = 0
        
        while (xpNeeded <= totalXP) {
            level++
            xpNeeded += getXPForLevel(level)
        }
        
        return level - 1
    }
    
    // Nombre del nivel
    fun getLevelName(level: Int): String {
        return when {
            level < 5 -> "🌱 Principiante"
            level < 10 -> "🔥 Aprendiz"
            level < 20 -> "⭐ Productivo"
            level < 30 -> "💎 Experto"
            level < 50 -> "👑 Maestro"
            level < 75 -> "🏆 Leyenda"
            else -> "🌟 Gran Maestro"
        }
    }
    
    // Bonus de XP por racha
    fun getStreakBonus(streak: Int): Float {
        return when {
            streak >= 30 -> 2.0f
            streak >= 14 -> 1.5f
            streak >= 7 -> 1.25f
            streak >= 3 -> 1.1f
            else -> 1.0f
        }
    }
}
