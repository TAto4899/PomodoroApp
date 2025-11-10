package com.pomodoro.app.achievements

import com.pomodoro.app.data.Achievement
import com.pomodoro.app.data.PomodoroRepository
import kotlinx.coroutines.flow.first

class AchievementManager(private val repository: PomodoroRepository) {
    
    suspend fun initializeAchievements() {
        val existingAchievements = repository.getAllAchievements().first()
        if (existingAchievements.isEmpty()) {
            defaultAchievements.forEach { repository.insertAchievement(it) }
        }
    }
    
    suspend fun checkAndUnlockAchievements(pomodorosCompleted: Int, currentStreak: Int) {
        val achievements = repository.getAllAchievements().first()
        
        achievements.forEach { achievement ->
            if (!achievement.isUnlocked) {
                val shouldUnlock = when (achievement.achievementType) {
                    "FIRST_POMODORO" -> pomodorosCompleted >= 1
                    "TEN_POMODOROS" -> pomodorosCompleted >= 10
                    "FIFTY_POMODOROS" -> pomodorosCompleted >= 50
                    "HUNDRED_POMODOROS" -> pomodorosCompleted >= 100
                    "FIVE_HUNDRED_POMODOROS" -> pomodorosCompleted >= 500
                    "STREAK_3" -> currentStreak >= 3
                    "STREAK_7" -> currentStreak >= 7
                    "STREAK_30" -> currentStreak >= 30
                    else -> false
                }
                
                if (shouldUnlock) {
                    val updated = achievement.copy(
                        isUnlocked = true,
                        unlockedDate = System.currentTimeMillis(),
                        currentCount = when (achievement.achievementType) {
                            in listOf("FIRST_POMODORO", "TEN_POMODOROS", "FIFTY_POMODOROS", 
                                     "HUNDRED_POMODOROS", "FIVE_HUNDRED_POMODOROS") -> pomodorosCompleted
                            else -> currentStreak
                        }
                    )
                    repository.updateAchievement(updated)
                }
            }
        }
    }
    
    companion object {
        val defaultAchievements = listOf(
            Achievement(
                achievementType = "FIRST_POMODORO",
                title = "Primer Paso",
                description = "Completa tu primer pomodoro",
                targetCount = 1,
                iconName = "🎯"
            ),
            Achievement(
                achievementType = "TEN_POMODOROS",
                title = "Comenzando",
                description = "Completa 10 pomodoros",
                targetCount = 10,
                iconName = "🔥"
            ),
            Achievement(
                achievementType = "FIFTY_POMODOROS",
                title = "Productivo",
                description = "Completa 50 pomodoros",
                targetCount = 50,
                iconName = "⭐"
            ),
            Achievement(
                achievementType = "HUNDRED_POMODOROS",
                title = "Centenario",
                description = "Completa 100 pomodoros",
                targetCount = 100,
                iconName = "💯"
            ),
            Achievement(
                achievementType = "FIVE_HUNDRED_POMODOROS",
                title = "Maestro del Tiempo",
                description = "Completa 500 pomodoros",
                targetCount = 500,
                iconName = "👑"
            ),
            Achievement(
                achievementType = "STREAK_3",
                title = "Constancia",
                description = "Mantén una racha de 3 días",
                targetCount = 3,
                iconName = "📅"
            ),
            Achievement(
                achievementType = "STREAK_7",
                title = "Semana Perfecta",
                description = "Mantén una racha de 7 días",
                targetCount = 7,
                iconName = "🏆"
            ),
            Achievement(
                achievementType = "STREAK_30",
                title = "Hábito Formado",
                description = "Mantén una racha de 30 días",
                targetCount = 30,
                iconName = "💎"
            )
        )
    }
}
