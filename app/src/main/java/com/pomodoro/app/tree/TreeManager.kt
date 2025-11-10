package com.pomodoro.app.tree

import com.pomodoro.app.data.Tree
import com.pomodoro.app.data.TreeType
import com.pomodoro.app.data.PomodoroRepository

class TreeManager(private val repository: PomodoroRepository) {
    
    private var currentTreeId: Long? = null
    
    suspend fun plantTree(durationMinutes: Int): Long {
        val totalPomodoros = repository.getTotalCompletedPomodoros()
        val treeType = determineTreeType(totalPomodoros)
        
        val tree = Tree(
            plantedAt = System.currentTimeMillis(),
            treeType = treeType.name,
            durationMinutes = durationMinutes,
            isAlive = true,
            sessionType = "WORK"
        )
        
        val treeId = repository.insertTree(tree)
        currentTreeId = treeId
        
        android.util.Log.d("TreeManager", "Tree planted: id=$treeId, type=${treeType.name}")
        return treeId
    }
    
    suspend fun completeTree(treeId: Long) {
        val tree = repository.getTreeById(treeId)
        tree?.let {
            repository.updateTree(it.copy(
                isAlive = true,
                completedAt = System.currentTimeMillis()
            ))
            android.util.Log.d("TreeManager", "Tree completed: id=$treeId ✅")
            currentTreeId = null
        }
    }
    
    suspend fun killTree(treeId: Long) {
        val tree = repository.getTreeById(treeId)
        tree?.let {
            repository.updateTree(it.copy(
                isAlive = false,
                completedAt = 0
            ))
            android.util.Log.d("TreeManager", "Tree died: id=$treeId 💀")
            currentTreeId = null
        }
    }
    
    fun determineTreeType(totalPomodoros: Int): TreeType {
        return when {
            totalPomodoros >= 200 -> TreeType.LEGENDARY
            totalPomodoros >= 150 -> TreeType.CACTUS
            totalPomodoros >= 100 -> TreeType.PALM
            totalPomodoros >= 50 -> TreeType.CHERRY
            totalPomodoros >= 25 -> TreeType.BIG_TREE
            totalPomodoros >= 10 -> TreeType.TREE
            totalPomodoros >= 5 -> TreeType.SMALL_TREE
            totalPomodoros >= 1 -> TreeType.SPROUT
            else -> TreeType.SEEDLING
        }
    }
    
    fun getGrowthStage(elapsedMinutes: Int, totalMinutes: Int): TreeType {
        val progress = elapsedMinutes.toFloat() / totalMinutes
        
        return when {
            progress >= 0.9f -> TreeType.BIG_TREE
            progress >= 0.7f -> TreeType.TREE
            progress >= 0.5f -> TreeType.SMALL_TREE
            progress >= 0.3f -> TreeType.SPROUT
            else -> TreeType.SEEDLING
        }
    }
    
    fun getCurrentTreeId(): Long? = currentTreeId
    
    fun clearCurrentTree() {
        currentTreeId = null
    }
}
