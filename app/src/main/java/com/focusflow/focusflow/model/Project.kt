package com.focusflow.focusflow.model

import java.util.UUID

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String? = null,
    val ownerId: String = "",
    val memberIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
