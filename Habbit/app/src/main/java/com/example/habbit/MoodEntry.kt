package com.example.habbit.models

data class MoodEntry(
    val id: String = System.currentTimeMillis().toString(),
    val emoji: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
