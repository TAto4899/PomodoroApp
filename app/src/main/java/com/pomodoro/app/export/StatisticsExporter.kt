package com.pomodoro.app.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.pomodoro.app.data.PomodoroSession
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class StatisticsExporter(private val context: Context) {
    
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    private val fileNameFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    
    fun exportToCSV(sessions: List<PomodoroSession>): File {
        val timestamp = fileNameFormat.format(Date())
        val fileName = "pomodoro_stats_$timestamp.csv"
        val file = File(context.cacheDir, fileName)
        
        file.bufferedWriter().use { writer ->
            // Header
            writer.write("Fecha,Tipo Sesión,Duración (min),Completado,Tarea\n")
            
            // Data rows
            sessions.forEach { session ->
                val date = dateFormat.format(Date(session.date))
                val type = when (session.sessionType) {
                    "WORK" -> "Trabajo"
                    "SHORT_BREAK" -> "Descanso Corto"
                    "LONG_BREAK" -> "Descanso Largo"
                    else -> session.sessionType
                }
                val completed = if (session.completed) "Sí" else "No"
                val task = session.taskLabel ?: "Sin tarea"
                
                writer.write("$date,$type,${session.durationMinutes},$completed,$task\n")
            }
        }
        
        return file
    }
    
    fun shareCSVFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Estadísticas Pomodoro")
            putExtra(Intent.EXTRA_TEXT, "Mis estadísticas de Pomodoro exportadas")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        val chooserIntent = Intent.createChooser(shareIntent, "Compartir estadísticas").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        
        context.startActivity(chooserIntent)
    }
    
    fun generateSummaryText(sessions: List<PomodoroSession>): String {
        val totalSessions = sessions.size
        val completedSessions = sessions.count { it.completed }
        val workSessions = sessions.count { it.sessionType == "WORK" && it.completed }
        val totalMinutes = sessions.filter { it.completed }.sumOf { it.durationMinutes }
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        
        val taskGroups = sessions
            .filter { it.taskLabel != null && it.completed }
            .groupBy { it.taskLabel }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
        
        return buildString {
            appendLine("📊 RESUMEN DE ESTADÍSTICAS POMODORO")
            appendLine("=" .repeat(40))
            appendLine()
            appendLine("📅 Total de sesiones: $totalSessions")
            appendLine("✅ Sesiones completadas: $completedSessions")
            appendLine("🍅 Pomodoros completados: $workSessions")
            appendLine("⏱️  Tiempo total: ${hours}h ${minutes}min")
            appendLine()
            
            if (taskGroups.isNotEmpty()) {
                appendLine("🏷️  TAREAS MÁS TRABAJADAS:")
                taskGroups.take(5).forEach { (task, count) ->
                    appendLine("   • $task: $count pomodoros")
                }
            }
        }
    }
}
