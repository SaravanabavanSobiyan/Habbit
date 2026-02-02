package com.example.habbit.utils

import android.content.Context
import com.example.habbit.models.Habit
import com.example.habbit.models.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferenceManager(private val context: Context) {
    private val sharedPreferences = context.getSharedPreferences("WellnessTracker", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Habits
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habits", json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = sharedPreferences.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Mood Entries
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        sharedPreferences.edit().putString("mood_entries", json).apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val json = sharedPreferences.getString("mood_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Settings
    fun setReminderEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("reminder_enabled", enabled).apply()
    }

    fun isReminderEnabled(): Boolean {
        return sharedPreferences.getBoolean("reminder_enabled", false)
    }

    fun setReminderInterval(interval: Int) {
        sharedPreferences.edit().putInt("reminder_interval", interval).apply()
    }

    fun getReminderInterval(): Int {
        return sharedPreferences.getInt("reminder_interval", 120) // Default 2 hours
    }

    fun setStepCounterEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("step_counter_enabled", enabled).apply()
    }

    fun isStepCounterEnabled(): Boolean {
        return sharedPreferences.getBoolean("step_counter_enabled", false)
    }

    fun setShakeDetectionEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("shake_detection_enabled", enabled).apply()
    }

    fun isShakeDetectionEnabled(): Boolean {
        return sharedPreferences.getBoolean("shake_detection_enabled", false)
    }

    fun setStepsToday(steps: Int) {
        sharedPreferences.edit().putInt("steps_today", steps).apply()
    }

    fun getStepsToday(): Int {
        return sharedPreferences.getInt("steps_today", 0)
    }

    fun setLastStepResetDate(date: String) {
        sharedPreferences.edit().putString("last_step_reset_date", date).apply()
    }

    fun getLastStepResetDate(): String {
        return sharedPreferences.getString("last_step_reset_date", "") ?: ""
    }

    // Clear all data
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }
}