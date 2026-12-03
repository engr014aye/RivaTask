package com.baghammai.rivatask.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.baghammai.rivatask.core.designsystem.*
import com.baghammai.rivatask.domain.repository.TaskRepository
import com.baghammai.rivatask.presentation.alltasks.AllTasksScreen
import com.baghammai.rivatask.presentation.alltasks.AllTasksViewModel
import com.baghammai.rivatask.presentation.components.GlassmorphicBottomBar
import com.baghammai.rivatask.presentation.components.SettingsBottomSheet
import com.baghammai.rivatask.presentation.components.TaskEditDialog
import com.baghammai.rivatask.presentation.today.TodayScreen
import com.baghammai.rivatask.presentation.today.TodayViewModel
import com.baghammai.rivatask.presentation.trash.TrashScreen
import com.baghammai.rivatask.presentation.trash.TrashViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigationScreen(
    repository: TaskRepository,
    modifier: Modifier = Modifier
) {
    var currentTabIndex by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val todayViewModel: TodayViewModel = viewModel { TodayViewModel(repository) }
    val allTasksViewModel: AllTasksViewModel = viewModel { AllTasksViewModel(repository) }
    val trashViewModel: TrashViewModel = viewModel { TrashViewModel(repository) }

    val allTasksUiState by allTasksViewModel.uiState.collectAsStateWithLifecycle()
    val trashUiState by trashViewModel.uiState.collectAsStateWithLifecycle()

    val totalTasks = allTasksUiState.totalInDb
    val activeTasks = allTasksUiState.tasks.count { !it.isCompleted }
    val completedTasks = totalTasks - activeTasks
    val trashCount = trashUiState.count

    if (showCreateDialog) {
        TaskEditDialog(
            initialTask = null,
            onSave = { newTask ->
                scope.launch {
                    repository.insertTask(newTask)
                    snackbarHostState.showSnackbar("Task created")
                }
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            totalTasks = totalTasks,
            activeTasks = activeTasks,
            completedTasks = completedTasks,
            trashCount = trashCount,
            onClearCompleted = {
                scope.launch {
                    repository.clearCompletedTasks()
                    snackbarHostState.showSnackbar("Completed tasks moved to Trash")
                }
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ScaffoldBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 80.dp)
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(RoyalBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "RivaTask",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkSlate
                            )
                            val subtitle = when (currentTabIndex) {
                                0 -> "Daily focus & agenda"
                                1 -> "Organize & manage all tasks"
                                else -> "Deleted tasks"
                            }
                            Text(
                                text = subtitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = MutedSlate
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Settings & Statistics",
                            tint = DarkSlate,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScaffoldBackground,
                    titleContentColor = DarkSlate
                )
            )
        },
        floatingActionButton = {
            if (currentTabIndex != 2) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = RoyalBlue,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier.padding(bottom = 76.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New Task",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            GlassmorphicBottomBar(
                currentTabIndex = currentTabIndex,
                onTabSelected = { currentTabIndex = it },
                trashCount = trashCount
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTabIndex) {
                0 -> TodayScreen(
                    viewModel = todayViewModel,
                    onOpenCreateTask = { showCreateDialog = true },
                    snackbarHostState = snackbarHostState
                )
                1 -> AllTasksScreen(
                    viewModel = allTasksViewModel,
                    onOpenCreateTask = { showCreateDialog = true },
                    snackbarHostState = snackbarHostState
                )
                2 -> TrashScreen(
                    viewModel = trashViewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }
}
