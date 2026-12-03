package com.baghammai.rivatask.presentation.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.domain.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrashUiState(
    val tasks: List<Task> = emptyList(),
    val count: Int = 0
)

class TrashViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    val uiState: StateFlow<TrashUiState> = repository.getTrashTasks()
        .map { tasks ->
            TrashUiState(
                tasks = tasks,
                count = tasks.size
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = TrashUiState()
        )

    fun restoreTask(taskId: Long) {
        viewModelScope.launch {
            repository.restoreTask(taskId)
        }
    }

    fun permanentlyDeleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.permanentlyDeleteTask(taskId)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }
}
