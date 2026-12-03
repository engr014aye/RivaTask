package com.baghammai.rivatask.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.baghammai.rivatask.data.local.entity.SubtaskEntity
import com.baghammai.rivatask.data.local.entity.TaskEntity
import com.baghammai.rivatask.domain.model.Subtask
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.domain.model.TaskCategory
import com.baghammai.rivatask.domain.model.TaskPriority

data class TaskWithSubtasks(
    @Embedded
    val task: TaskEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "taskId"
    )
    val subtasks: List<SubtaskEntity> = emptyList()
) {
    fun toDomainModel(): Task {
        return Task(
            id = task.id,
            title = task.title,
            notes = task.notes,
            dueDate = task.dueDate,
            priority = TaskPriority.fromString(task.priority),
            category = TaskCategory.fromString(task.category),
            isCompleted = task.isCompleted,
            isDeleted = task.isDeleted,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt,
            subtasks = subtasks.map {
                Subtask(
                    id = it.id,
                    taskId = it.taskId,
                    title = it.title,
                    isCompleted = it.isCompleted,
                    createdAt = it.createdAt
                )
            }
        )
    }
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        notes = notes,
        dueDate = dueDate,
        priority = priority.name,
        category = category.name,
        isCompleted = isCompleted,
        isDeleted = isDeleted,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Subtask.toEntity(parentTaskId: Long): SubtaskEntity {
    return SubtaskEntity(
        id = id,
        taskId = parentTaskId,
        title = title,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}
