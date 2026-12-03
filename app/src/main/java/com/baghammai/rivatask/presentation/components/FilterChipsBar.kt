package com.baghammai.rivatask.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baghammai.rivatask.core.designsystem.*
import com.baghammai.rivatask.domain.model.TaskCategory
import com.baghammai.rivatask.domain.model.TaskPriority
import com.baghammai.rivatask.domain.model.TaskSortMode
import com.baghammai.rivatask.domain.model.TaskStatusFilter

@Composable
fun FilterChipsBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    sortMode: TaskSortMode,
    onSortModeChange: (TaskSortMode) -> Unit,
    statusFilter: TaskStatusFilter,
    onStatusFilterChange: (TaskStatusFilter) -> Unit,
    priorityFilter: TaskPriority?,
    onPriorityFilterChange: (TaskPriority?) -> Unit,
    categoryFilter: TaskCategory?,
    onCategoryFilterChange: (TaskCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ScaffoldBackground)
            .padding(vertical = 8.dp)
    ) {
        // Search bar + Sort button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search tasks or notes...", fontSize = 13.sp, color = LightSlate) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MutedSlate,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = MutedSlate,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box {
                IconButton(
                    onClick = { showSortMenu = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceWhite)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort tasks",
                        tint = RoyalBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    shape = RoundedCornerShape(12.dp),
                    containerColor = SurfaceWhite
                ) {
                    TaskSortMode.entries.forEach { mode ->
                        val isSelected = sortMode == mode
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = mode.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) RoyalBlue else DarkSlate
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) RoyalBlue else LightSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showSortMenu = false
                                onSortModeChange(mode)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status filters
            TaskStatusFilter.entries.forEach { status ->
                ChipItem(
                    label = status.label,
                    isSelected = statusFilter == status,
                    onClick = { onStatusFilterChange(status) }
                )
            }

            VerticalBar()

            // Priority filters
            ChipItem(
                label = "All Priorities",
                isSelected = priorityFilter == null,
                onClick = { onPriorityFilterChange(null) }
            )
            TaskPriority.entries.forEach { p ->
                ChipItem(
                    label = p.label,
                    isSelected = priorityFilter == p,
                    dotColor = p.color,
                    onClick = { onPriorityFilterChange(if (priorityFilter == p) null else p) }
                )
            }

            VerticalBar()

            // Category filters
            ChipItem(
                label = "All Categories",
                isSelected = categoryFilter == null,
                onClick = { onCategoryFilterChange(null) }
            )
            TaskCategory.entries.forEach { cat ->
                ChipItem(
                    label = cat.label,
                    isSelected = categoryFilter == cat,
                    icon = cat.icon,
                    iconColor = cat.color,
                    onClick = { onCategoryFilterChange(if (categoryFilter == cat) null else cat) }
                )
            }
        }
    }
}

@Composable
private fun VerticalBar() {
    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .width(1.dp)
            .height(18.dp)
            .background(CardBorder)
    )
}

@Composable
private fun ChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    dotColor: Color? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null
) {
    Row(
        modifier = Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) RoyalBlue else SurfaceWhite)
            .border(
                width = 1.dp,
                color = if (isSelected) RoyalBlue else CardBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) White else dotColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) White else (iconColor ?: MutedSlate),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) White else DarkSlate
        )
    }
}
