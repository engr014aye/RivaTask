package com.baghammai.rivatask.presentation.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.baghammai.rivatask.core.designsystem.*
import com.baghammai.rivatask.domain.model.Task
import com.baghammai.rivatask.presentation.components.*
import kotlinx.coroutines.launch

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Today Summary Card with Circular Progress
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp)),
                color = SurfaceWhite,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalBlueLight)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TODAY'S FOCUS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val title = when {
                            uiState.totalCount == 0 -> "No tasks due today"
                            uiState.completedCount == uiState.totalCount -> "All done for today! 🎉"
                            else -> "${uiState.completedCount} of ${uiState.totalCount} tasks done"
                        }

                        Text(
                            text = title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkSlate
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val subtitle = if (uiState.totalCount == 0) {
                            "Enjoy your free day or schedule a new task."
                        } else {
                            "${uiState.totalCount - uiState.completedCount} task(s) remaining for today."
                        }

                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = MutedSlate
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    AnimatedCircularProgressRing(
                        completed = uiState.completedCount,
                        total = uiState.totalCount,
                        size = 88.dp,
                        strokeWidth = 8.5.dp
                    )
                }
            }
        }

        // Section header
        if (uiState.tasks.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY & OVERDUE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlate
                    )
                    Text(
                        text = "${uiState.tasks.size} task(s)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkSlate
                    )
                }
            }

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
        } else {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.WbSunny,
                    title = "No tasks scheduled for today",
                    subtitle = "Create a task with today's due date or check your All Tasks tab to plan ahead.",
                    actionLabel = "Add Today's Task",
                    onAction = onOpenCreateTask,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp)
                )
            }
        }
    }
}
