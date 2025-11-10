package com.pomodoro.app.sound

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher

class SoundManager(private val context: Context) {
    
    enum class SoundType {
        WORK_COMPLETE,
        BREAK_COMPLETE,
        SESSION_START
    }
    
    private val defaultSounds = mapOf(
        SoundType.WORK_COMPLETE to RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
        SoundType.BREAK_COMPLETE to RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
        SoundType.SESSION_START to null
    )
    
    fun playSound(soundType: SoundType, customUri: String? = null) {
        val uri = if (customUri != null) {
            Uri.parse(customUri)
        } else {
            defaultSounds[soundType] ?: return
        }
        
        try {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun getAvailableSounds(): List<SoundOption> {
        val ringtoneManager = RingtoneManager(context)
        ringtoneManager.setType(RingtoneManager.TYPE_NOTIFICATION)
        val cursor = ringtoneManager.cursor
        
        val sounds = mutableListOf<SoundOption>()
        sounds.add(SoundOption("default", "Sonido predeterminado", defaultSounds[SoundType.WORK_COMPLETE].toString()))
        
        while (cursor.moveToNext()) {
            val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
            val uri = ringtoneManager.getRingtoneUri(cursor.position)
            sounds.add(SoundOption(cursor.position.toString(), title, uri.toString()))
        }
        
        return sounds
    }
    
    companion object {
        const val PREFS_NAME = "sound_preferences"
        const val KEY_WORK_COMPLETE_SOUND = "work_complete_sound"
        const val KEY_BREAK_COMPLETE_SOUND = "break_complete_sound"
        
        fun saveSoundPreference(context: Context, key: String, uri: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(key, uri)
                .apply()
        }
        
        fun getSoundPreference(context: Context, key: String): String? {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(key, null)
        }
    }
}

data class SoundOption(
    val id: String,
    val name: String,
    val uri: String
)
