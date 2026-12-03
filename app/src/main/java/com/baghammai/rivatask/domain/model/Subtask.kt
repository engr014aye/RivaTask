package com.baghammai.rivatask.domain.model

data class Subtask(
    val id: Long = 0,
    val taskId: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
