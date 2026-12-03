package com.baghammai.rivatask.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun TaskCard(
    task: Task,
    onTap: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleSubtask: (Subtask) -> Unit,
    modifier: Modifier = Modifier,
    isTrash: Boolean = false,
    onRestore: (() -> Unit)? = null,
    onPermanentDelete: (() -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }

    if (isTrash) {
        TaskCardContent(
            task = task,
            isTrash = true,
            isExpanded = isExpanded,
            onExpandToggle = { isExpanded = !isExpanded },
            onTap = {},
            onToggleComplete = {},
            onDelete = {},
            onDuplicate = {},
            onToggleSubtask = {},
            onRestore = onRestore,
            onPermanentDelete = onPermanentDelete,
            modifier = modifier
        )
    } else {
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        onToggleComplete()
                        false // return false so card doesn't vanish, it toggles complete
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        onDelete()
                        true
                    }
                    SwipeToDismissBoxValue.Settled -> false
                }
            }
        )

        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val direction = dismissState.dismissDirection
                val color by animateColorAsState(
                    targetValue = when (dismissState.targetValue) {
                        SwipeToDismissBoxValue.StartToEnd ->
                            if (task.isCompleted) MutedSlate else PriorityLow
                        SwipeToDismissBoxValue.EndToStart -> PriorityHigh
                        else -> Color.Transparent
                    },
                    label = "dismissBgColor"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = when (direction) {
                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                        else -> Alignment.CenterEnd
                    }
                ) {
                    if (direction == SwipeToDismissBoxValue.StartToEnd) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.AutoMirrored.Rounded.Undo else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (task.isCompleted) "Mark Active" else "Complete",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Move to Trash",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            },
            modifier = modifier
        ) {
            TaskCardContent(
                task = task,
                isTrash = false,
                isExpanded = isExpanded,
                onExpandToggle = { isExpanded = !isExpanded },
                onTap = onTap,
                onToggleComplete = onToggleComplete,
                onDelete = onDelete,
                onDuplicate = onDuplicate,
                onToggleSubtask = onToggleSubtask,
                onRestore = null,
                onPermanentDelete = null
            )
        }
    }
}

@Composable
private fun TaskCardContent(
    task: Task,
    isTrash: Boolean,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    onTap: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleSubtask: (Subtask) -> Unit,
    onRestore: (() -> Unit)?,
    onPermanentDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val isDone = task.isCompleted

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = if (isDone) CardBorder.copy(alpha = 0.6f) else CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = !isTrash, onClick = onTap),
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Checkbox, Title + Notes, Menu or Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                if (!isTrash) {
                    val checkBg by animateColorAsState(
                        targetValue = if (isDone) RoyalBlue else Color.Transparent,
                        animationSpec = tween(150),
                        label = "checkBg"
                    )

                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp, end = 12.dp)
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(checkBg)
                            .border(
                                width = 2.dp,
                                color = if (isDone) RoyalBlue else CardBorder,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable(onClick = onToggleComplete),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = task.title,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 15.sp,
                        fontWeight = if (isDone) FontWeight.Medium else FontWeight.SemiBold,
                        color = if (isDone) LightSlate else DarkSlate,
                        textDecoration = if (isDone) TextDecoration.LineThrough else null
                    )

                    if (!task.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = task.notes,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 12.sp,
                            color = if (isDone) LightSlate else MutedSlate,
                            lineHeight = 16.sp
                        )
                    }
                }

                if (!isTrash) {
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Options",
                                tint = MutedSlate,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = RoundedCornerShape(12.dp),
                            containerColor = SurfaceWhite
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit", fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onTap()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate", fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDuplicate()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Move to Trash",
                                        color = PriorityHigh,
                                        fontSize = 14.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = PriorityHigh,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                }
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onRestore?.invoke() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restore,
                                contentDescription = "Restore",
                                tint = RoyalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onPermanentDelete?.invoke() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = "Permanent Delete",
                                tint = PriorityHigh,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Meta row: Due Date, Priority, Category, Subtasks
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Due date
                if (task.dueDate != null) {
                    val isOverdue = task.isOverdue
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isOverdue) PriorityHighBg else SurfaceSecondary)
                            .border(
                                width = 1.dp,
                                color = if (isOverdue) PriorityHighBorder else CardBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isOverdue) PriorityHigh else MutedSlate,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = DateTimeUtils.formatDueDate(task.dueDate),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOverdue) PriorityHigh else MutedSlate
                        )
                    }
                }

                // Priority Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(task.priority.backgroundColor)
                        .border(
                            width = 1.dp,
                            color = task.priority.borderColor,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = task.priority.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = task.priority.color
                    )
                }

                // Category Chip
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(task.category.backgroundColor)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = task.category.icon,
                        contentDescription = null,
                        tint = task.category.color,
                        modifier = Modifier.size(12.dp)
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

                // Subtask expander
                if (task.hasSubtasks) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalBlueLight)
                            .clickable(onClick = onExpandToggle)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${task.completedSubtasksCount}/${task.totalSubtasksCount}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Expandable in-card Subtasks
            AnimatedVisibility(visible = isExpanded && task.hasSubtasks) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = CardBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    task.subtasks.forEach { subtask ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable(enabled = !isTrash) { onToggleSubtask(subtask) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (subtask.isCompleted) RoyalBlue else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (subtask.isCompleted) RoyalBlue else CardBorder,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (subtask.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = subtask.title,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = if (subtask.isCompleted) LightSlate else DarkSlate,
                                textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else null
                            )
                        }
                    }
                }
            }
        }
    }
}
