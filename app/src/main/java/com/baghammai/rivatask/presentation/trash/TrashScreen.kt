package com.baghammai.rivatask.presentation.trash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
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
import com.baghammai.rivatask.presentation.components.ConfirmationDialog
import com.baghammai.rivatask.presentation.components.EmptyStateView
import com.baghammai.rivatask.presentation.components.TaskCard
import kotlinx.coroutines.launch

@Composable
fun TrashScreen(
    viewModel: TrashViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showEmptyTrashDialog by remember { mutableStateOf(false) }
    var taskToPermanentlyDelete by remember { mutableStateOf<Task?>(null) }

    if (showEmptyTrashDialog) {
        ConfirmationDialog(
            title = "Empty Trash?",
            message = "All ${uiState.count} task(s) in the Trash will be permanently deleted. This action cannot be undone.",
            confirmLabel = "Empty Trash",
            confirmColor = PriorityHigh,
            icon = Icons.Rounded.DeleteSweep,
            onConfirm = {
                showEmptyTrashDialog = false
                viewModel.emptyTrash()
                scope.launch {
                    snackbarHostState.showSnackbar("Trash emptied")
                }
            },
            onDismiss = { showEmptyTrashDialog = false }
        )
    }

    if (taskToPermanentlyDelete != null) {
        val task = taskToPermanentlyDelete!!
        ConfirmationDialog(
            title = "Delete Permanently?",
            message = "Are you sure you want to permanently delete \"${task.title}\"? This cannot be undone.",
            confirmLabel = "Delete Forever",
            confirmColor = PriorityHigh,
            icon = Icons.Rounded.DeleteOutline,
            onConfirm = {
                taskToPermanentlyDelete = null
                viewModel.permanentlyDeleteTask(task.id)
            },
            onDismiss = { taskToPermanentlyDelete = null }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Banner with Empty Trash action
        if (uiState.tasks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSecondary)
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MutedSlate,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${uiState.count} task(s) in Trash",
                    fontSize = 12.sp,
                    color = MutedSlate,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { showEmptyTrashDialog = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        tint = PriorityHigh,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Empty Trash",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PriorityHigh
                    )
                }
            }
        }

        if (uiState.tasks.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.DeleteOutline,
                title = "Trash is empty",
                subtitle = "Deleted tasks will appear here. You can restore them or delete them permanently anytime."
            )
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
                        isTrash = true,
                        onTap = {},
                        onToggleComplete = {},
                        onDelete = {},
                        onDuplicate = {},
                        onToggleSubtask = {},
                        onRestore = {
                            viewModel.restoreTask(task.id)
                            scope.launch {
                                snackbarHostState.showSnackbar("Restored \"${task.title}\"")
                            }
                        },
                        onPermanentDelete = {
                            taskToPermanentlyDelete = task
                        }
                    )
                }
            }
        }
    }
}
