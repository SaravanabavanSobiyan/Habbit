package com.example.habbit.models

import java.util.Date

data class Habit(
    val id: String = System.currentTimeMillis().toString(),
    var name: String,
    var description: String = "",
    var isCompleted: Boolean = false,
    var createdAt: Long = System.currentTimeMillis(),
    var targetTime: String = ""
)
