package com.baghammai.rivatask.presentation.alltasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.baghammai.rivatask.core.designsystem.*
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.domain.model.TaskStatusFilter
import com.baghammai.rivatask.presentation.components.*
import kotlinx.coroutines.launch

@Composable
fun AllTasksScreen(
    viewModel: AllTasksViewModel,
    onOpenCreateTask: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var selectedTaskForDetail by remember { mutableStateOf<Task?>(null) }
    var selectedTaskForEdit by remember { mutableStateOf<Task?>(null) }

    if (selectedTaskForDetail != null) {
        TaskDetailSheet(
            task = selectedTaskForDetail!!,
            onEdit = {
                selectedTaskForEdit = selectedTaskForDetail
            },
            onDuplicate = {
                viewModel.duplicateTask(selectedTaskForDetail!!.id)
            },
            onDelete = {
                val task = selectedTaskForDetail!!
                viewModel.deleteTask(task)
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Moved \"${task.title}\" to Trash",
                        actionLabel = "UNDO",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTask(task.id)
                    }
                }
            },
            onToggleComplete = {
                viewModel.toggleComplete(selectedTaskForDetail!!)
            },
            onToggleSubtask = { subtask ->
                viewModel.toggleSubtask(subtask)
            },
            onDismiss = { selectedTaskForDetail = null }
        )
    }

    if (selectedTaskForEdit != null) {
        TaskEditDialog(
            initialTask = selectedTaskForEdit,
            onSave = { updated ->
                viewModel.saveTask(updated)
            },
            onDismiss = { selectedTaskForEdit = null }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Filter & Sort Bar
        FilterChipsBar(
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = { viewModel.setSearchQuery(it) },
            sortMode = uiState.sortMode,
            onSortModeChange = { viewModel.setSortMode(it) },
            statusFilter = uiState.statusFilter,
            onStatusFilterChange = { viewModel.setStatusFilter(it) },
            priorityFilter = uiState.priorityFilter,
            onPriorityFilterChange = { viewModel.setPriorityFilter(it) },
            categoryFilter = uiState.categoryFilter,
            onCategoryFilterChange = { viewModel.setCategoryFilter(it) }
        )

        // Count row + Clear filters button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TASKS (${uiState.tasks.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate
            )

            val hasActiveFilter = uiState.searchQuery.isNotBlank() ||
                    uiState.priorityFilter != null ||
                    uiState.categoryFilter != null ||
                    uiState.statusFilter != TaskStatusFilter.ALL

            if (hasActiveFilter) {
                Text(
                    text = "Clear Filters",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue,
                    modifier = Modifier.clickable { viewModel.resetFilters() }
                )
            }
        }

        // List or Empty State
        if (uiState.tasks.isEmpty()) {
            if (uiState.totalInDb == 0) {
                EmptyStateView(
                    icon = Icons.Rounded.Checklist,
                    title = "No tasks yet",
                    subtitle = "Get organized and boost productivity. Create your first task to get started.",
                    actionLabel = "Create Your First Task",
                    onAction = onOpenCreateTask
                )
            } else {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching tasks",
                    subtitle = "No tasks found matching your active search or filter criteria.",
                    actionLabel = "Reset Filters",
                    onAction = { viewModel.resetFilters() }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp, top = 4.dp)
            ) {
                items(
                    items = uiState.tasks,
                    key = { it.id }
                ) { task ->
                    TaskCard(
                        task = task,
                        onTap = { selectedTaskForDetail = task },
                        onToggleComplete = { viewModel.toggleComplete(task) },
                        onDelete = {
                            viewModel.deleteTask(task)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Moved \"${task.title}\" to Trash",
                                    actionLabel = "UNDO",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreTask(task.id)
                                }
                            }
                        },
                        onDuplicate = {
                            viewModel.duplicateTask(task.id)
                            scope.launch {
                                snackbarHostState.showSnackbar("Task duplicated")
                            }
                        },
                        onToggleSubtask = { subtask ->
                            viewModel.toggleSubtask(subtask)
                        }
                    )
                }
            }
        }
    }
}
