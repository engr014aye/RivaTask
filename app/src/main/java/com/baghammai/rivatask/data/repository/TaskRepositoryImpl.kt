package com.baghammai.rivatask.data.repository

import android.util.Log
import com.baghammai.rivatask.data.local.dao.SubtaskDao
import com.baghammai.rivatask.data.local.dao.TaskDao
import com.baghammai.rivatask.data.local.model.toEntity
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val subtaskDao: SubtaskDao
) : TaskRepository {

    override fun getAllActiveTasks(): Flow<List<Task>> {
        return taskDao.getAllActiveTasks()
            .map { list -> list.map { it.toDomainModel() } }
            .catch { e ->
                Log.e("TaskRepository", "Error getting all active tasks", e)
                emit(emptyList())
            }
            .flowOn(Dispatchers.IO)
    }

    override fun getTodayTasks(): Flow<List<Task>> {
        return taskDao.getAllActiveTasks()
            .map { list ->
                list.map { it.toDomainModel() }
                    .filter { it.isDueToday || it.isOverdue }
            }
            .catch { e ->
                Log.e("TaskRepository", "Error getting today tasks", e)
                emit(emptyList())
            }
            .flowOn(Dispatchers.IO)
    }

    override fun getTrashTasks(): Flow<List<Task>> {
        return taskDao.getTrashTasks()
            .map { list -> list.map { it.toDomainModel() } }
            .catch { e ->
                Log.e("TaskRepository", "Error getting trash tasks", e)
                emit(emptyList())
            }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun getTaskById(id: Long): Task? = withContext(Dispatchers.IO) {
        try {
            taskDao.getTaskById(id)?.toDomainModel()
        } catch (e: Exception) {
            Log.e("TaskRepository", "Error getting task by id", e)
            null
        }
    }

    override suspend fun insertTask(task: Task): Long = withContext(Dispatchers.IO) {
        try {
            val taskId = taskDao.insertTask(task.toEntity())
            if (task.subtasks.isNotEmpty()) {
                val subtaskEntities = task.subtasks.map { it.toEntity(taskId) }
                subtaskDao.insertSubtasks(subtaskEntities)
            }
            taskId
        } catch (e: Exception) {
            Log.e("TaskRepository", "Error inserting task", e)
            -1L
        }
    }

    override suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) {
            try {
                taskDao.updateTask(task.toEntity().copy(updatedAt = System.currentTimeMillis()))
                subtaskDao.deleteSubtasksForTask(task.id)
                if (task.subtasks.isNotEmpty()) {
                    val subtaskEntities = task.subtasks.map { it.toEntity(task.id) }
                    subtaskDao.insertSubtasks(subtaskEntities)
                }
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error updating task", e)
            }
        }
    }

    override suspend fun toggleTaskComplete(taskId: Long, isCompleted: Boolean) {
        withContext(Dispatchers.IO) {
            try {
                taskDao.toggleComplete(taskId, isCompleted, System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error toggling task complete", e)
            }
        }
    }

    override suspend fun softDeleteTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            try {
                taskDao.setDeletedStatus(taskId, true, System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error soft deleting task", e)
            }
        }
    }

    override suspend fun restoreTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            try {
                taskDao.setDeletedStatus(taskId, false, System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error restoring task", e)
            }
        }
    }

    override suspend fun permanentlyDeleteTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            try {
                taskDao.deletePermanently(taskId)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error permanently deleting task", e)
            }
        }
    }

    override suspend fun emptyTrash() {
        withContext(Dispatchers.IO) {
            try {
                taskDao.emptyTrash()
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error emptying trash", e)
            }
        }
    }

    override suspend fun clearCompletedTasks() {
        withContext(Dispatchers.IO) {
            try {
                taskDao.clearCompletedTasks(System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error clearing completed tasks", e)
            }
        }
    }

    override suspend fun duplicateTask(taskId: Long): Task? = withContext(Dispatchers.IO) {
        try {
            val original = taskDao.getTaskById(taskId)?.toDomainModel() ?: return@withContext null
            val now = System.currentTimeMillis()
            val duplicated = original.copy(
                id = 0,
                title = "${original.title} (Copy)",
                isCompleted = false,
                isDeleted = false,
                createdAt = now,
                updatedAt = now,
                subtasks = original.subtasks.map { it.copy(id = 0, isCompleted = false, createdAt = now) }
            )
            val newId = insertTask(duplicated)
            if (newId > 0) getTaskById(newId) else null
        } catch (e: Exception) {
            Log.e("TaskRepository", "Error duplicating task", e)
            null
        }
    }

    override suspend fun toggleSubtaskComplete(subtaskId: Long, isCompleted: Boolean) {
        withContext(Dispatchers.IO) {
            try {
                subtaskDao.toggleSubtaskComplete(subtaskId, isCompleted)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error toggling subtask", e)
            }
        }
    }

    override suspend fun deleteSubtask(subtaskId: Long) {
        withContext(Dispatchers.IO) {
            try {
                subtaskDao.deleteSubtask(subtaskId)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Error deleting subtask", e)
            }
        }
    }
}
