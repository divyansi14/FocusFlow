package com.focusflow.focusflow.model

import java.util.UUID

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String? = null,
    val assigneeId: String? = null,
    val dueAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val projectId: String? = null,
    val status: TaskStatus = TaskStatus.TODO
)
