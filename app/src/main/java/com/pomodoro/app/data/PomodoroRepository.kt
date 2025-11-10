package com.pomodoro.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

class PomodoroRepository(private val dao: PomodoroDao) {
    
    fun getTodayPomodoros(): Flow<Int> {
        val startOfDay = getStartOfDayMillis()
        return dao.getCompletedPomodoros(startOfDay)
    }
    
    fun getWeekSessions(): Flow<List<PomodoroSession>> {
        val startOfWeek = getStartOfWeekMillis()
        return dao.getSessionsSince(startOfWeek)
    }
    
    fun getAllSessionsFlow(): Flow<List<PomodoroSession>> {
        val oneMonthAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        return dao.getSessionsSince(oneMonthAgo)
    }
    
    fun getAllActiveTasks(): Flow<List<Task>> {
        return dao.getAllActiveTasks()
    }
    
    suspend fun insertSession(session: PomodoroSession) {
        dao.insertSession(session)
    }
    
    suspend fun insertTask(task: Task) {
        dao.insertTask(task)
    }
    
    suspend fun updateTask(task: Task) {
        dao.updateTask(task)
    }
    
    fun getSettings(): Flow<Settings?> {
        return dao.getSettings()
    }
    
    suspend fun saveSettings(settings: Settings) {
        dao.saveSettings(settings)
    }
    
    suspend fun getOrCreateSettings(): Settings {
        return dao.getSettings().first() ?: Settings().also {
            dao.saveSettings(it)
        }
    }
    
    // Achievement methods
    fun getAllAchievements(): Flow<List<Achievement>> {
        return dao.getAllAchievements()
    }
    
    suspend fun insertAchievement(achievement: Achievement) {
        dao.insertAchievement(achievement)
    }
    
    suspend fun updateAchievement(achievement: Achievement) {
        dao.updateAchievement(achievement)
    }
    
    suspend fun getAchievementByType(type: String): Achievement? {
        return dao.getAchievementByType(type)
    }
    
    // Statistics methods
    fun getAllSessions(): Flow<List<PomodoroSession>> {
        return dao.getSessionsSince(0)
    }
    
    suspend fun getTotalCompletedPomodoros(): Int {
        return dao.getCompletedPomodoros(0).first()
    }
    
    private fun getStartOfDayMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    private fun getStartOfWeekMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    // Trees methods
    suspend fun insertTree(tree: Tree): Long {
        return dao.insertTree(tree)
    }
    
    suspend fun updateTree(tree: Tree) {
        dao.updateTree(tree)
    }
    
    fun getAllTrees(): Flow<List<Tree>> {
        return dao.getAllTrees()
    }
    
    fun getAliveTrees(): Flow<List<Tree>> {
        return dao.getAliveTrees()
    }
    
    suspend fun getAliveTreesCount(): Int {
        return dao.getAliveTreesCount()
    }
    
    suspend fun getTreeById(treeId: Long): Tree? {
        return dao.getTreeById(treeId)
    }
    
    // User progress methods
    fun getUserProgress(): Flow<UserProgress?> {
        return dao.getUserProgress()
    }
    
    suspend fun saveUserProgress(progress: UserProgress) {
        dao.saveUserProgress(progress)
    }
    
    suspend fun getUserProgressSync(): UserProgress? {
        return dao.getUserProgressSync()
    }
    
    // Initialize user progress if doesn't exist
    suspend fun initializeUserProgress() {
        val existing = dao.getUserProgressSync()
        if (existing == null) {
            dao.saveUserProgress(UserProgress())
        }
    }
}
