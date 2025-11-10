package com.pomodoro.app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val sessionType: String,
    val durationMinutes: Int,
    val completed: Boolean,
    val taskLabel: String? = null
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Int,
    val createdAt: Long,
    val isActive: Boolean = true
)

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey
    val id: Int = 1,
    val workDuration: Int = 25,
    val shortBreakDuration: Int = 5,
    val longBreakDuration: Int = 15,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val selectedSoundUri: String? = null,
    val darkMode: Boolean = false,
    val autoStartBreaks: Boolean = false,
    val autoStartWork: Boolean = false,
    val autoEnableDnd: Boolean = false,
    val workCompleteSoundUri: String? = null,
    val breakCompleteSoundUri: String? = null,
    val focusModeEnabled: Boolean = false,
    val blockedApps: String = "",
    val timerStyle: String = "CIRCLE_PROGRESS"
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val achievementType: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedDate: Long? = null,
    val iconName: String
)

@Entity(tableName = "statistics_cache")
data class StatisticsCache(
    @PrimaryKey
    val date: String,
    val pomodorosCompleted: Int,
    val totalMinutes: Int,
    val tasksWorkedOn: Int
)

@Dao
interface PomodoroDao {
    @Insert
    suspend fun insertSession(session: PomodoroSession): Long
    
    @Query("SELECT * FROM pomodoro_sessions WHERE date >= :startDate ORDER BY date DESC")
    fun getSessionsSince(startDate: Long): Flow<List<PomodoroSession>>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE date >= :startDate AND date < :endDate")
    fun getSessionsBetween(startDate: Long, endDate: Long): Flow<List<PomodoroSession>>
    
    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE sessionType = 'WORK' AND completed = 1 AND date >= :startDate")
    fun getCompletedPomodoros(startDate: Long): Flow<Int>
    
    @Query("SELECT * FROM tasks WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActiveTasks(): Flow<List<Task>>
    
    @Insert
    suspend fun insertTask(task: Task): Long
    
    @Update
    suspend fun updateTask(task: Task)
    
    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettings(): Flow<Settings?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: Settings)
    
    // Achievements queries
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, id ASC")
    fun getAllAchievements(): Flow<List<Achievement>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)
    
    @Update
    suspend fun updateAchievement(achievement: Achievement)
    
    @Query("SELECT * FROM achievements WHERE achievementType = :type LIMIT 1")
    suspend fun getAchievementByType(type: String): Achievement?
    
    // Statistics cache
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStatisticsCache(stats: StatisticsCache)
    
    @Query("SELECT * FROM statistics_cache WHERE date = :date")
    suspend fun getStatisticsForDate(date: String): StatisticsCache?
    
    // Trees queries
    @Insert
    suspend fun insertTree(tree: Tree): Long
    
    @Update
    suspend fun updateTree(tree: Tree)
    
    @Query("SELECT * FROM trees ORDER BY plantedAt DESC")
    fun getAllTrees(): Flow<List<Tree>>
    
    @Query("SELECT * FROM trees WHERE isAlive = 1 ORDER BY plantedAt DESC")
    fun getAliveTrees(): Flow<List<Tree>>
    
    @Query("SELECT COUNT(*) FROM trees WHERE isAlive = 1")
    suspend fun getAliveTreesCount(): Int
    
    @Query("SELECT * FROM trees WHERE id = :treeId")
    suspend fun getTreeById(treeId: Long): Tree?
    
    // User progress queries
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgress(): Flow<UserProgress?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProgress(progress: UserProgress)
    
    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressSync(): UserProgress?
}

@Database(
    entities = [
        PomodoroSession::class, 
        Task::class, 
        Settings::class, 
        Achievement::class, 
        StatisticsCache::class,
        Tree::class,
        UserProgress::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PomodoroDatabase : RoomDatabase() {
    abstract fun pomodoroDao(): PomodoroDao
    
    companion object {
        @Volatile
        private var INSTANCE: PomodoroDatabase? = null
        
        fun getDatabase(context: Context): PomodoroDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PomodoroDatabase::class.java,
                    "pomodoro_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
