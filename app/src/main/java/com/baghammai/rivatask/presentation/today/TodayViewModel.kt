package com.baghammai.rivatask.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baghammai.rivatask.domain.model.Subtask
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.domain.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val tasks: List<Task> = emptyList(),
    val totalCount: Int = 0,
    val completedCount: Int = 0
)

class TodayViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = repository.getTodayTasks()
        .map { tasks ->
            TodayUiState(
                tasks = tasks,
                totalCount = tasks.size,
                completedCount = tasks.count { it.isCompleted }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = TodayUiState()
        )

    fun toggleComplete(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskComplete(task.id, !task.isCompleted)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.softDeleteTask(task.id)
        }
    }

    fun restoreTask(taskId: Long) {
        viewModelScope.launch {
            repository.restoreTask(taskId)
        }
    }

    fun duplicateTask(taskId: Long) {
        viewModelScope.launch {
            repository.duplicateTask(taskId)
        }
    }

    fun toggleSubtask(subtask: Subtask) {
        viewModelScope.launch {
            repository.toggleSubtaskComplete(subtask.id, !subtask.isCompleted)
        }
    }

    fun saveTask(task: Task) {
        viewModelScope.launch {
            if (task.id == 0L) {
                repository.insertTask(task)
            } else {
                repository.updateTask(task)
            }
        }
    }
}
