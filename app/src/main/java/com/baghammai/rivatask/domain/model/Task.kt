package com.baghammai.rivatask.domain.model

import com.baghammai.rivatask.core.util.DateTimeUtils

data class Task(
    val id: Long = 0,
    val title: String,
    val notes: String? = null,
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val subtasks: List<Subtask> = emptyList()
) {
    val hasSubtasks: Boolean
        get() = subtasks.isNotEmpty()

    val completedSubtasksCount: Int
        get() = subtasks.count { it.isCompleted }

    val totalSubtasksCount: Int
        get() = subtasks.size

    val subtasksProgress: Float
        get() = if (hasSubtasks) completedSubtasksCount.toFloat() / totalSubtasksCount else 0f

    val isDueToday: Boolean
        get() = DateTimeUtils.isToday(dueDate)

    val isOverdue: Boolean
        get() = DateTimeUtils.isOverdue(dueDate, isCompleted)
}
