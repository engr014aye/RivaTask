package com.baghammai.rivatask.presentation.alltasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baghammai.rivatask.domain.model.*
import com.baghammai.rivatask.domain.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskFilterParams(
    val query: String = "",
    val sortMode: TaskSortMode = TaskSortMode.DUE_DATE,
    val statusFilter: TaskStatusFilter = TaskStatusFilter.ALL,
    val priorityFilter: TaskPriority? = null,
    val categoryFilter: TaskCategory? = null
)

data class AllTasksUiState(
    val tasks: List<Task> = emptyList(),
    val totalInDb: Int = 0,
    val searchQuery: String = "",
    val sortMode: TaskSortMode = TaskSortMode.DUE_DATE,
    val statusFilter: TaskStatusFilter = TaskStatusFilter.ALL,
    val priorityFilter: TaskPriority? = null,
    val categoryFilter: TaskCategory? = null
)

class AllTasksViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _filterParams = MutableStateFlow(TaskFilterParams())

    val uiState: StateFlow<AllTasksUiState> = combine(
        repository.getAllActiveTasks(),
        _filterParams
    ) { allTasks: List<Task>, filters: TaskFilterParams ->
        var filtered: List<Task> = allTasks

        // 1. Keyword search (title & notes)
        if (filters.query.isNotBlank()) {
            val q = filters.query.trim().lowercase()
            filtered = filtered.filter {
                it.title.lowercase().contains(q) || (it.notes?.lowercase()?.contains(q) == true)
            }
        }

        // 2. Status filter
        when (filters.statusFilter) {
            TaskStatusFilter.ACTIVE -> filtered = filtered.filter { !it.isCompleted }
            TaskStatusFilter.COMPLETED -> filtered = filtered.filter { it.isCompleted }
            TaskStatusFilter.ALL -> Unit
        }

        // 3. Priority filter
        if (filters.priorityFilter != null) {
            filtered = filtered.filter { it.priority == filters.priorityFilter }
        }

        // 4. Category filter
        if (filters.categoryFilter != null) {
            filtered = filtered.filter { it.category == filters.categoryFilter }
        }

        // 5. Sorting
        val comparator = Comparator<Task> { a, b ->
            if (a.isCompleted != b.isCompleted) {
                if (a.isCompleted) 1 else -1
            } else {
                when (filters.sortMode) {
                    TaskSortMode.DUE_DATE -> {
                        val dueA = a.dueDate
                        val dueB = b.dueDate
                        if (dueA == null && dueB == null) b.createdAt.compareTo(a.createdAt)
                        else if (dueA == null) 1
                        else if (dueB == null) -1
                        else dueA.compareTo(dueB)
                    }
                    TaskSortMode.PRIORITY -> {
                        val pA = a.priority.sortWeight
                        val pB = b.priority.sortWeight
                        if (pA != pB) pB.compareTo(pA) // High first
                        else b.createdAt.compareTo(a.createdAt)
                    }
                    TaskSortMode.ALPHABET -> a.title.lowercase().compareTo(b.title.lowercase())
                    TaskSortMode.RECENTLY_CREATED -> b.createdAt.compareTo(a.createdAt)
                }
            }
        }
        val sorted = filtered.sortedWith(comparator)

        AllTasksUiState(
            tasks = sorted,
            totalInDb = allTasks.size,
            searchQuery = filters.query,
            sortMode = filters.sortMode,
            statusFilter = filters.statusFilter,
            priorityFilter = filters.priorityFilter,
            categoryFilter = filters.categoryFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AllTasksUiState()
    )

    fun setSearchQuery(query: String) {
        _filterParams.update { it.copy(query = query) }
    }

    fun setSortMode(mode: TaskSortMode) {
        _filterParams.update { it.copy(sortMode = mode) }
    }

    fun setStatusFilter(status: TaskStatusFilter) {
        _filterParams.update { it.copy(statusFilter = status) }
    }

    fun setPriorityFilter(priority: TaskPriority?) {
        _filterParams.update { it.copy(priorityFilter = priority) }
    }

    fun setCategoryFilter(category: TaskCategory?) {
        _filterParams.update { it.copy(categoryFilter = category) }
    }

    fun resetFilters() {
        _filterParams.value = TaskFilterParams()
    }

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
