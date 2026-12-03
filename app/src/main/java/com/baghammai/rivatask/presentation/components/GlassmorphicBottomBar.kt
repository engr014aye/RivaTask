package com.baghammai.rivatask.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baghammai.rivatask.core.designsystem.*

sealed class NavTab(val index: Int, val title: String, val icon: ImageVector) {
    data object Today : NavTab(0, "Today", Icons.Rounded.WbSunny)
    data object AllTasks : NavTab(1, "All Tasks", Icons.Rounded.Checklist)
    data object Trash : NavTab(2, "Trash", Icons.Rounded.Delete)
}

@Composable
fun GlassmorphicBottomBar(
    currentTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    trashCount: Int,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(NavTab.Today, NavTab.AllTasks, NavTab.Trash)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = GlassShadow,
                    spotColor = GlassShadow
                )
                .clip(RoundedCornerShape(32.dp))
                .background(GlassBackground)
                .border(
                    width = 1.5.dp,
                    color = GlassBorder,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = currentTabIndex == tab.index
                val interactionSource = remember { MutableInteractionSource() }

                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) RoyalBlueLight else androidx.compose.ui.graphics.Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "pillBgAnimation"
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onTabSelected(tab.index) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (tab is NavTab.Trash && trashCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = PriorityHigh,
                                    contentColor = White
                                ) {
                                    Text(
                                        text = if (trashCount > 99) "99+" else "$trashCount",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (isSelected) RoyalBlue else MutedSlate,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) RoyalBlue else MutedSlate,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                    }
                }
            }
        }
    }
}
