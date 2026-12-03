package com.baghammai.rivatask.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baghammai.rivatask.core.designsystem.*
import com.baghammai.rivatask.core.util.DateTimeUtils
import com.baghammai.rivatask.domain.model.Subtask
import com.baghammai.rivatask.domain.model.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailSheet(
    task: Task,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleSubtask: (Subtask) -> Unit,
    onDismiss: () -> Unit
) {
    val isDone = task.isCompleted

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            // Header with tags and actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(task.priority.backgroundColor)
                        .border(1.dp, task.priority.borderColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.priority.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = task.priority.color
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Category Chip
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(task.category.backgroundColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = task.category.icon,
                        contentDescription = null,
                        tint = task.category.color,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = task.category.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = task.category.color
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { onDismiss(); onDuplicate() }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Duplicate",
                        tint = DarkSlate,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(onClick = { onDismiss(); onEdit() }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit",
                        tint = DarkSlate,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(onClick = { onDismiss(); onDelete() }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = PriorityHigh,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            HorizontalDivider(color = CardBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                // Title with Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp, end = 12.dp)
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isDone) RoyalBlue else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (isDone) RoyalBlue else CardBorder,
                                shape = RoundedCornerShape(7.dp)
                            )
                            .clickable { onToggleComplete() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = task.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) LightSlate else DarkSlate,
                        textDecoration = if (isDone) TextDecoration.LineThrough else null,
                        lineHeight = 24.sp
                    )
                }

                // Due Date
                if (task.dueDate != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (task.isOverdue) PriorityHigh else MutedSlate,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Due: ${DateTimeUtils.formatDueDate(task.dueDate)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (task.isOverdue) PriorityHigh else MutedSlate
                        )
                    }
                }

                // Notes
                if (!task.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "NOTES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlate
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = task.notes,
                            fontSize = 13.sp,
                            color = DarkSlate,
                            lineHeight = 19.sp
                        )
                    }
                }

                // Subtasks
                if (task.hasSubtasks) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "SUBTASKS (${task.completedSubtasksCount}/${task.totalSubtasksCount})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlate
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    task.subtasks.forEach { subtask ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceSecondary)
                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                .clickable { onToggleSubtask(subtask) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (subtask.isCompleted) RoyalBlue else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (subtask.isCompleted) RoyalBlue else CardBorder,
                                        shape = RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (subtask.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = subtask.title,
                                fontSize = 13.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                color = if (subtask.isCompleted) LightSlate else DarkSlate,
                                textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else null
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
