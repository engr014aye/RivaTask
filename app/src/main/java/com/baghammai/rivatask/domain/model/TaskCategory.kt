package com.baghammai.rivatask.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.baghammai.rivatask.core.designsystem.*

enum class TaskCategory(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val backgroundColor: Color
) {
    PERSONAL("Personal", Icons.Rounded.Person, CatPersonal, CatPersonalBg),
    WORK("Work", Icons.Rounded.Work, CatWork, CatWorkBg),
    STUDY("Study", Icons.AutoMirrored.Rounded.MenuBook, CatStudy, CatStudyBg),
    ERRANDS("Errands", Icons.Rounded.ShoppingBag, CatErrands, CatErrandsBg);

    companion object {
        fun fromString(value: String?): TaskCategory {
            return when (value?.uppercase()) {
                "WORK" -> WORK
                "STUDY" -> STUDY
                "ERRANDS" -> ERRANDS
                else -> PERSONAL
            }
        }
    }
}
