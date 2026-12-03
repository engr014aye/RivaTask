package com.baghammai.rivatask.domain.model

import androidx.compose.ui.graphics.Color
import com.baghammai.rivatask.core.designsystem.*

enum class TaskPriority(
    val label: String,
    val color: Color,
    val backgroundColor: Color,
    val borderColor: Color,
    val sortWeight: Int
) {
    LOW("Low", PriorityLow, PriorityLowBg, PriorityLowBorder, 1),
    MEDIUM("Medium", PriorityMedium, PriorityMediumBg, PriorityMediumBorder, 2),
    HIGH("High", PriorityHigh, PriorityHighBg, PriorityHighBorder, 3);

    companion object {
        fun fromString(value: String?): TaskPriority {
            return when (value?.uppercase()) {
                "HIGH" -> HIGH
                "LOW" -> LOW
                else -> MEDIUM
            }
        }
    }
}
