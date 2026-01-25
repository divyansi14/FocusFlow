package com.focusflow.focusflow.model
import java.util.UUID

data class Habit (

    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String? = null,
    val streak: Int = 0,
    val lastCompletedAt: Long? = null,
    val reminderMillis: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)
