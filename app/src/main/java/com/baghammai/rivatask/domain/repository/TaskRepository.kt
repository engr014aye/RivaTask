package com.baghammai.rivatask.domain.repository

import com.baghammai.rivatask.domain.model.Subtask
import com.baghammai.rivatask.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllActiveTasks(): Flow<List<Task>>
    fun getTodayTasks(): Flow<List<Task>>
    fun getTrashTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?

    suspend fun insertTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun toggleTaskComplete(taskId: Long, isCompleted: Boolean)
    suspend fun softDeleteTask(taskId: Long)
    suspend fun restoreTask(taskId: Long)
    suspend fun permanentlyDeleteTask(taskId: Long)
    suspend fun emptyTrash()
    suspend fun clearCompletedTasks()
    suspend fun duplicateTask(taskId: Long): Task?

    suspend fun toggleSubtaskComplete(subtaskId: Long, isCompleted: Boolean)
    suspend fun deleteSubtask(subtaskId: Long)
}
