package com.baghammai.rivatask.data.local.dao

import androidx.room.*
import com.baghammai.rivatask.data.local.entity.TaskEntity
import com.baghammai.rivatask.data.local.model.TaskWithSubtasks
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllActiveTasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE isDeleted = 1 ORDER BY updatedAt DESC")
    fun getTrashTasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskWithSubtasks?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, updatedAt = :updatedAt WHERE id = :id")
    suspend fun toggleComplete(id: Long, isCompleted: Boolean, updatedAt: Long)

    @Query("UPDATE tasks SET isDeleted = :isDeleted, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setDeletedStatus(id: Long, isDeleted: Boolean, updatedAt: Long)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deletePermanently(id: Long)

    @Query("DELETE FROM tasks WHERE isDeleted = 1")
    suspend fun emptyTrash()

    @Query("UPDATE tasks SET isDeleted = 1, updatedAt = :updatedAt WHERE isCompleted = 1 AND isDeleted = 0")
    suspend fun clearCompletedTasks(updatedAt: Long)
}
