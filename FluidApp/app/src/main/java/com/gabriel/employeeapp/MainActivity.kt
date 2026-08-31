package com.gabriel.employeeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import kotlinx.coroutines.launch
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import com.gabriel.employeeapp.ui.theme.eisenhower
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.gabriel.employeeapp.data.model.Habit
import com.gabriel.employeeapp.data.model.Schedule
import com.gabriel.employeeapp.data.model.TaskItem
import com.gabriel.employeeapp.ui.theme.EmployeeAppTheme
import androidx.compose.ui.graphics.drawscope.DrawScope
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*

fun DrawScope.drawHalftone(
    color: Color,
    dotRadius: Float = 1f,
    spacing: Float = 8f
) {
    val rows = (size.height / spacing).toInt()
    val cols = (size.width / spacing).toInt()

    for (r in 0..rows) {
        for (c in 0..cols) {
            drawCircle(
                color = color,
                radius = dotRadius,
                center = Offset(c * spacing, r * spacing)
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmployeeAppTheme {
                MainContainer()
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Tasks : Screen("tasks")
    object Habits : Screen("habits")
    object Schedule : Screen("schedules")
    object Analysis : Screen("analysis")
    object AddTask : Screen("addTask")
    object AddHabit : Screen("addHabit")
    object AddSchedule : Screen("addSchedule")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer() {
    val navController = rememberNavController()
    val viewModel: TaskViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val uiEvent by viewModel.uiEvents.collectAsState()

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showEditSheet by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }
    
    var showHabitEditSheet by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<Habit?>(null) }

    var showScheduleEditSheet by remember { mutableStateOf(false) }
    var scheduleToEdit by remember { mutableStateOf<Schedule?>(null) }

    if (showEditSheet || showHabitEditSheet || showScheduleEditSheet) {
        BackHandler {
            scope.launch {
                sheetState.hide()
                showEditSheet = false
                showHabitEditSheet = false
                showScheduleEditSheet = false
                taskToEdit = null
                habitToEdit = null
                scheduleToEdit = null
            }
        }
    }

    LaunchedEffect(uiEvent) {
        uiEvent?.let { event ->
            if (event.contains("UNDO_DELETE")) {
                val parts = event.split("|")
                val result = snackbarHostState.showSnackbar(
                    message = parts[0],
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    parts.getOrNull(2)?.toIntOrNull()?.let { viewModel.restoreTask(it) }
                }
            } else {
                snackbarHostState.showSnackbar(event)
            }
            viewModel.clearEvent()
        }
    }

    if (showEditSheet && taskToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showEditSheet = false
                taskToEdit = null
            },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            EditTaskScreen(
                viewModel = viewModel,
                task = taskToEdit!!,
                onBack = {
                    showEditSheet = false
                    taskToEdit = null
                }
            )
        }
    }

    if (showHabitEditSheet && habitToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showHabitEditSheet = false
                habitToEdit = null
            },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            EditHabitScreen(
                viewModel = viewModel,
                habit = habitToEdit!!,
                onBack = {
                    showHabitEditSheet = false
                    habitToEdit = null
                }
            )
        }
    }

    if (showScheduleEditSheet && scheduleToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showScheduleEditSheet = false
                scheduleToEdit = null
            },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            EditScheduleScreen(
                viewModel = viewModel,
                schedule = scheduleToEdit!!,
                onBack = {
                    showScheduleEditSheet = false
                    scheduleToEdit = null
                }
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                tonalElevation = 0.dp,
                modifier = Modifier.border(width = 1.dp, color = MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                val items = listOf(
                    NavigationItem(Screen.Dashboard.route, "Home", Icons.Default.Home, Icons.Outlined.Home),
                    NavigationItem(Screen.Tasks.route, "Backlog", Icons.Default.List, Icons.Outlined.List),
                    NavigationItem(Screen.Habits.route, "Habits", Icons.Default.Star, Icons.Outlined.Star),
                    NavigationItem(Screen.Schedule.route, "Schedule", Icons.Default.DateRange, Icons.Outlined.DateRange),
                    NavigationItem(Screen.Analysis.route, "Analysis", Icons.Default.Info, Icons.Outlined.Info)
                )
                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon, 
                                contentDescription = item.label
                            ) 
                        },
                        label = { Text(item.label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentDestination?.route == Screen.Tasks.route || currentDestination?.route == Screen.Dashboard.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddTask.route) },
                    shape = RoundedCornerShape(8.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.bounceClick { navController.navigate(Screen.AddTask.route) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task", modifier = Modifier.size(24.dp))
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(400)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(400)) },
            exitTransition = { fadeOut(tween(400)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(400)) },
            popEnterTransition = { fadeIn(tween(400)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) },
            popExitTransition = { fadeOut(tween(400)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) }
        ) {
            composable(Screen.Dashboard.route) { 
                DashboardScreen(
                    viewModel,
                    onEditTask = { task ->
                        taskToEdit = task
                        showEditSheet = true
                    },
                    onEditHabit = { habit ->
                        habitToEdit = habit
                        showHabitEditSheet = true
                    },
                    onEditSchedule = { schedule ->
                        scheduleToEdit = schedule
                        showScheduleEditSheet = true
                    }
                )
            }
            composable(Screen.Tasks.route) { 
                TaskScreen(
                    viewModel = viewModel,
                    onAddTaskClick = { navController.navigate(Screen.AddTask.route) },
                    onEditTask = { task ->
                        taskToEdit = task
                        showEditSheet = true
                    }
                )
            }
            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            // Removed "editTask/{taskId}" composable as it is now a BottomSheet
            composable(Screen.Habits.route) { 
                HabitScreen(
                    viewModel, 
                    onAddHabitClick = { navController.navigate(Screen.AddHabit.route) },
                    onEditHabit = { habit ->
                        habitToEdit = habit
                        showHabitEditSheet = true
                    }
                ) 
            }
            composable(Screen.AddHabit.route) { AddHabitScreen(viewModel, onBack = { navController.popBackStack() }) }
            composable(Screen.Schedule.route) { 
                ScheduleScreen(
                    viewModel, 
                    onAddScheduleClick = { navController.navigate(Screen.AddSchedule.route) },
                    onEditSchedule = { schedule ->
                        scheduleToEdit = schedule
                        showScheduleEditSheet = true
                    }
                ) 
            }
            composable(Screen.AddSchedule.route) { AddScheduleScreen(viewModel, onBack = { navController.popBackStack() }) }
            composable(Screen.Analysis.route) { AnalysisScreen(viewModel) }
        }
    }
}

data class NavigationItem(val route: String, val label: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector)

// --- Interaction Utilities ---

@Composable
fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit = {}): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "bounce"
    )

    return this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

// --- Dashboard Utilities ---

private fun getTimeOfDay(item: Any): String {
    val timeStr = when (item) {
        is TaskItem -> item.startTime
        is Schedule -> item.startTime
        else -> null
    }

    if (timeStr.isNullOrBlank()) return "Anytime"

    val hour = timeStr.split(":").firstOrNull()?.toIntOrNull() ?: return "Anytime"

    return when (hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        in 17..20 -> "Evening"
        else -> "Night"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeDismissItem(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color by animateColorAsState(
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                    else -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                }, label = "dismiss_color"
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        content = { content() }
    )
}

// --- Screens ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: TaskViewModel, 
    onEditTask: (TaskItem) -> Unit,
    onEditHabit: (Habit) -> Unit,
    onEditSchedule: (Schedule) -> Unit
) {
    val flowItemsState by viewModel.flowItems.collectAsState()
    val recommendedTask by viewModel.recommendedTask.collectAsState()
    var availableTime by remember { mutableFloatStateOf(60f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            Text(
                text = "hello, kyle",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )


            Spacer(modifier = Modifier.height(24.dp))

            // Availability Input
            Text("Available Time: ${availableTime.toInt()} mins", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = availableTime,
                onValueChange = { availableTime = it },
                valueRange = 5f..180f,
                steps = 34,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Focus Recommendation Card
            FocusRecommendationCard(
                recommendedTask = recommendedTask,
                onRefresh = { viewModel.getRecommendation(availableTime.toInt()) },
                onAccept = { task -> task.id?.let { viewModel.acceptRecommendation(it) } }
            )

            Spacer(modifier = Modifier.height(32.dp))
            
            Spacer(modifier = Modifier.height(16.dp))
        }

        when (val state = flowItemsState) {
            is TaskViewModel.UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is TaskViewModel.UiState.Success -> {
                val groupedItems = state.data.groupBy { getTimeOfDay(it) }
                val timeOrder = listOf("Morning", "Afternoon", "Evening", "Night", "Anytime")
                
                timeOrder.forEach { timeLabel ->
                    val itemsInGroup = groupedItems[timeLabel]
                    if (!itemsInGroup.isNullOrEmpty()) {
                        item(key = "header-$timeLabel") {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }
                            items(
                                items = itemsInGroup,
                                key = { item -> 
                                    when(item) {
                                        is TaskItem -> "task-${item.id}"
                                        is Habit -> "habit-${item.id}"
                                        is Schedule -> "sch-${item.id}"
                                        else -> item.hashCode()
                                    }
                                }
                            ) { item ->
                                when (item) {
                                    is TaskItem -> {
                                        SwipeDismissItem(
                                            onDismiss = { item.id?.let { viewModel.deleteTask(it) } }
                                        ) {
                                            TaskCard(
                                                task = item,
                                                onDelete = { item.id?.let { viewModel.deleteTask(it) } },
                                                onToggle = { viewModel.toggleTask(item) },
                                                onEdit = { onEditTask(item) }
                                            )
                                        }
                                    }
                                    is Habit -> {
                                        SwipeDismissItem(
                                            onDismiss = { item.id?.let { viewModel.deleteHabit(it) } }
                                        ) {
                                            HabitMiniCard(
                                                habit = item,
                                                onToggle = { item.id?.let { viewModel.trackHabit(it) } },
                                                onEdit = { onEditHabit(item) }
                                            )
                                        }
                                    }
                                    is Schedule -> {
                                        SwipeDismissItem(
                                            onDismiss = { item.id?.let { viewModel.deleteSchedule(it) } }
                                        ) {
                                            ScheduleMiniCard(
                                                schedule = item,
                                                onToggle = { item.id?.let { viewModel.toggleSchedule(it) } },
                                                onEdit = { onEditSchedule(item) }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                    }
                }
                
                if (state.data.isEmpty()) {
                    item { EmptyFlowState() }
                }
            }
            is TaskViewModel.UiState.Error -> {
                item { ErrorState(message = state.message, onRetry = { viewModel.refreshAll() }) }
            }
        }

    }
}

@Composable
fun FocusRecommendationCard(
    recommendedTask: TaskItem?,
    onRefresh: () -> Unit,
    onAccept: (TaskItem) -> Unit
) {
    val ink = MaterialTheme.colorScheme.primary
    val paper = MaterialTheme.colorScheme.background

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = paper)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHalftone(color = ink.copy(alpha = 0.05f))
            }
            
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "RECOMMENDED FOCUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ink,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                if (recommendedTask != null) {
                    Text(
                        recommendedTask.name.lowercase(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                        color = ink
                    )
                    Text(
                        "strategic • Q${recommendedTask.priorityQuadrant} • ${recommendedTask.duration}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { onAccept(recommendedTask) },
                        colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = paper),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("START SESSION", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Text(
                        "flow is clear.",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                        color = ink
                    )
                }
            }
            
            TextButton(
                onClick = onRefresh,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text("REFRESH", style = MaterialTheme.typography.labelSmall, color = ink)
            }
        }
    }
}

@Composable
fun EmptyFlowState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(16.dp))
        Text("all caught up.", style = MaterialTheme.typography.titleMedium)
        Text("your flow is perfectly clear.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Oops! Something went wrong", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text("Retry")
        }
    }
}

@Composable
fun HabitMiniCard(habit: Habit, onToggle: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().bounceClick(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(habit.name.lowercase(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            if (habit.completed) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun ScheduleMiniCard(schedule: Schedule, onToggle: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = if (schedule.completed) MaterialTheme.colorScheme.outline.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(4.dp))
                    .background(if (schedule.completed) MaterialTheme.colorScheme.secondary else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (schedule.completed) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    schedule.name.lowercase(), 
                    style = MaterialTheme.typography.bodyLarge, 
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (schedule.completed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                )
                Text("${schedule.startTime} - ${schedule.endTime}", style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel, onAddTaskClick: () -> Unit, onEditTask: (TaskItem) -> Unit) {
    val tasks by viewModel.tasks.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("BACKLOG", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )

        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks) { task ->
                TaskCard(
                    task = task,
                    onToggle = { viewModel.toggleTask(task) },
                    onDelete = { task.id?.let { viewModel.deleteTask(it) } },
                    onEdit = { onEditTask(task) }
                )
            }
        }
    }
}

@Composable
fun TaskCard(
    task: TaskItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit = {}
) {
    val qColor = when (task.priorityQuadrant) {
        1 -> MaterialTheme.eisenhower.q1
        2 -> MaterialTheme.eisenhower.q2
        3 -> MaterialTheme.eisenhower.q3
        else -> MaterialTheme.eisenhower.q4
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(
            containerColor = if (task.completed) MaterialTheme.colorScheme.outline.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(1.dp, qColor, RoundedCornerShape(4.dp))
                    .background(if (task.completed) qColor else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (task.completed) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.name.lowercase(),
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.completed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!task.dueDate.isNullOrEmpty()) {
                        Text(
                            text = task.dueDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (!task.tag.isNullOrEmpty()) {
                        Text(
                            text = "#${task.tag.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun AnalysisScreen(viewModel: TaskViewModel) {
    val distribution by viewModel.taskDistribution.collectAsState()
    val quadrants by viewModel.quadrantDistribution.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "life balance",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
            modifier = Modifier.padding(16.dp)
        )
        Text(
            text = "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        LifeBalanceChart(distribution, quadrants)

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("RATIO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                
                val q2Percent = ((quadrants[2] ?: 0f) * 100).toInt()
                
                LinearProgressIndicator(
                    progress = { quadrants[2] ?: 0f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Q2 FOCUS: $q2Percent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("INSIGHTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))

                val needsPercent = ((distribution["Needs"] ?: 0f) * 100).toInt()
                val wantsPercent = ((distribution["Wants"] ?: 0f) * 100).toInt()

                Text("• $needsPercent% allocated to obligations.", style = MaterialTheme.typography.bodyLarge)
                Text("• $wantsPercent% allocated to growth.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun LifeBalanceChart(distribution: Map<String, Float>, quadrants: Map<Int, Float>) {
    val focusScore = if (distribution.isEmpty()) 0 else {
        ((distribution["Needs"] ?: 0f) * 100).toInt()
    }
    
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val q1Color = MaterialTheme.eisenhower.q1
    val q2Color = MaterialTheme.eisenhower.q2
    val q3Color = MaterialTheme.eisenhower.q3
    val q4Color = MaterialTheme.eisenhower.q4

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHalftone(color = primaryColor.copy(alpha = 0.03f))
            
            var startAngle = -90f
            
            if (distribution.isEmpty()) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.1f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                )
            } else {
                // Outer ring: Needs vs Wants (1dp hairline)
                val distColors = listOf(primaryColor, secondaryColor)
                var idx = 0
                distribution.forEach { (_, percentage) ->
                    val sweepAngle = percentage * 360f
                    drawArc(
                        color = distColors[idx % 2],
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                    startAngle += sweepAngle
                    idx++
                }

                // Inner Eisenhower Blocks (Monochrome Tints)
                startAngle = -90f
                val qColors = listOf(q1Color, q2Color, q3Color, q4Color)
                for (i in 1..4) {
                    val p = quadrants[i] ?: 0f
                    val sweepAngle = p * 360f
                    if (sweepAngle > 0) {
                        drawArc(
                            color = qColors[i-1].copy(alpha = 0.8f),
                            startAngle = startAngle,
                            sweepAngle = sweepAngle - 2f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 24f),
                            size = size.copy(width = size.width - 80f, height = size.height - 80f),
                            topLeft = Offset(40f, 40f)
                        )
                    }
                    startAngle += sweepAngle
                }
            }
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BALANCE", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
            Text("$focusScore%", style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp), fontWeight = FontWeight.Black)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(viewModel: TaskViewModel, onAddHabitClick: () -> Unit, onEditHabit: (Habit) -> Unit) {
    val habits by viewModel.habits.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHabitClick, shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        }
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())) {
            Text(
                "habits",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            HabitCalendarStrip()

            Spacer(modifier = Modifier.height(24.dp))

            ActivityHeatmap(habits = habits)

            Spacer(modifier = Modifier.height(24.dp))

            habits.forEach { habit ->
                SwipeDismissItem(
                    onDismiss = { habit.id?.let { viewModel.deleteHabit(it) } }
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .bounceClick(onClick = {
                                habit.id?.let {
                                    viewModel.trackHabit(it)
                                }
                            }),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        habit.name.lowercase(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onEditHabit(habit) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(
                                    "REMAINING THIS WEEK: ${habit.remainingThisWeek}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (habit.completionLogs.isNotEmpty()) {
                                    Text(
                                        "LOGS: ${habit.completionLogs.size} completions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                                    .background(if (habit.completed) MaterialTheme.colorScheme.primary else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                if (habit.completed) Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Complete",
                                    tint = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityHeatmap(habits: List<Habit>) {
    Text("", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(modifier = Modifier.height(8.dp))

    val allLogs = habits.flatMap { it.completionLogs }
    val calendar = Calendar.getInstance()
    
    // Simple mapping: 4 weeks x 7 days

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val now = System.currentTimeMillis()
            val dayMillis = 24 * 60 * 60 * 1000L
            
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val daysAgo = (3 - row) * 7 + (6 - col)
                        val cellDateStart = now - (daysAgo * dayMillis)
                        val cellDateEnd = cellDateStart + dayMillis
                        
                        val completions = allLogs.count { it.time in cellDateStart until cellDateEnd }
                        
                        val color = when {
                            completions >= 3 -> MaterialTheme.colorScheme.primary
                            completions == 2 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            completions == 1 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(color)
                                .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp))
                        )
                    }
                }
                if (row < 3) Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun HabitCalendarStrip() {
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val today = 2 

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEachIndexed { index, day ->
                val isToday = index == today
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(day, style = MaterialTheme.typography.labelSmall, color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (index < today) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < today) Icon(Icons.Default.Check, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.background)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(viewModel: TaskViewModel, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("7") }
    var category by remember { mutableStateOf("Health") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("New Habit") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = null) } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Habit Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = frequency, onValueChange = { frequency = it }, label = { Text("Times per week") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                viewModel.addHabit(name, frequency.toIntOrNull() ?: 7, category)
                onBack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Create Habit")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(viewModel: TaskViewModel, onAddScheduleClick: () -> Unit, onEditSchedule: (Schedule) -> Unit) {
    val schedules by viewModel.schedules.collectAsState()
    val scrollState = rememberScrollState()
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddScheduleClick, shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add Schedule")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                "timeline",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                modifier = Modifier.padding(16.dp)
            )

            Box(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                Canvas(modifier = Modifier
                    .fillMaxWidth()
                    .height(1440.dp) // 24 hours * 60dp per hour
                    .padding(horizontal = 16.dp)
                ) {
                    val hourHeight = 60.dp.toPx()
                    val timelineStart = 60.dp.toPx()

                    // Draw hour lines and labels
                    for (i in 0..24) {
                        val y = i * hourHeight
                        drawLine(
                            color = surfaceVariant,
                            start = Offset(timelineStart, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )

                        val timeText = String.format("%02d:00", i)
                        drawContext.canvas.nativeCanvas.drawText(
                            timeText,
                            0f,
                            y + 4.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = onSurface.toArgb()
                                textSize = 10.sp.toPx()
                                textAlign = android.graphics.Paint.Align.LEFT
                                typeface = android.graphics.Typeface.MONOSPACE
                            }
                        )
                    }

                    // Draw Schedule Items
                    schedules.forEach { sch ->
                        try {
                            val startLocal = LocalTime.parse(sch.startTime)
                            val endLocal = LocalTime.parse(sch.endTime)

                            val startMinutes = startLocal.hour * 60 + startLocal.minute
                            val endMinutes = endLocal.hour * 60 + endLocal.minute

                            val yStart = (startMinutes / 60f) * hourHeight
                            val yEnd = (endMinutes / 60f) * hourHeight

                            val rectHeight = yEnd - yStart

                            drawRect(
                                color = primaryColor.copy(alpha = 0.05f),
                                topLeft = Offset(timelineStart + 8.dp.toPx(), yStart + 2.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(size.width - timelineStart - 16.dp.toPx(), rectHeight - 4.dp.toPx())
                            )
                            
                            drawRect(
                                color = primaryColor,
                                topLeft = Offset(timelineStart + 8.dp.toPx(), yStart + 2.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(2.dp.toPx(), rectHeight - 4.dp.toPx())
                            )

                            drawContext.canvas.nativeCanvas.drawText(
                                sch.name.lowercase(),
                                timelineStart + 20.dp.toPx(),
                                yStart + 20.dp.toPx(),
                                android.graphics.Paint().apply {
                                    color = onSurface.toArgb()
                                    textSize = 14.sp.toPx()
                                    isFakeBoldText = true
                                }
                            )
                        } catch (e: Exception) {
                            // Handle parsing error
                        }
                    }

                    // Current time indicator
                    val now = LocalTime.now()
                    val nowMinutes = now.hour * 60 + now.minute
                    val yNow = (nowMinutes / 60f) * hourHeight

                    drawLine(
                        color = primaryColor,
                        start = Offset(timelineStart, yNow),
                        end = Offset(size.width, yNow),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleScreen(viewModel: TaskViewModel, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("10:00") }
    var day by remember { mutableStateOf("MONDAY") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("New Commitment") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = null) } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = start, onValueChange = { start = it }, label = { Text("Start Time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = end, onValueChange = { end = it }, label = { Text("End Time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = day, onValueChange = { day = it }, label = { Text("Day of Week") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                viewModel.addSchedule(name, start, end, day)
                onBack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Commitment")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitScreen(viewModel: TaskViewModel, habit: Habit, onBack: () -> Unit) {
    var name by remember { mutableStateOf(habit.name) }
    var frequency by remember { mutableStateOf(habit.frequencyPerWeek.toString()) }
    var category by remember { mutableStateOf(habit.category ?: "Health") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Habit") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = null) } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Habit Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = frequency, onValueChange = { frequency = it }, label = { Text("Times per week") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                viewModel.updateHabit(habit.copy(name = name, frequencyPerWeek = frequency.toIntOrNull() ?: 7, category = category))
                onBack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Changes")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScheduleScreen(viewModel: TaskViewModel, schedule: Schedule, onBack: () -> Unit) {
    var name by remember { mutableStateOf(schedule.name) }
    var start by remember { mutableStateOf(schedule.startTime) }
    var end by remember { mutableStateOf(schedule.endTime) }
    var day by remember { mutableStateOf(schedule.dayOfWeek) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Commitment") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = null) } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = start, onValueChange = { start = it }, label = { Text("Start Time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = end, onValueChange = { end = it }, label = { Text("End Time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            TextField(value = day, onValueChange = { day = it }, label = { Text("Day of Week") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                viewModel.updateSchedule(schedule.copy(name = name, startTime = start, endTime = end, dayOfWeek = day))
                onBack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Changes")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(viewModel: TaskViewModel, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var taskType by remember { mutableStateOf("NEED") }
    var priorityQuadrant by remember { mutableIntStateOf(2) } // Default to Q2
    var duration by remember { mutableStateOf("30") }
    
    var selectedDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Define Task", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = "Close") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("What needs to be done?", style = MaterialTheme.typography.headlineSmall) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                ),
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = taskType == "NEED",
                    onClick = { taskType = "NEED" },
                    label = { Text("Need (Obligation)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = taskType == "WANT",
                    onClick = { taskType = "WANT" },
                    label = { Text("Want (Growth)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Category Tag", style = MaterialTheme.typography.labelLarge)
            TextField(
                value = tag,
                onValueChange = { tag = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Work, Health, Personal...") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Due: $selectedDate", modifier = Modifier.clickable { showDatePicker = true }, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Duration (mins): ", style = MaterialTheme.typography.bodyLarge)
                TextField(
                    value = duration,
                    onValueChange = { if (it.all { char -> char.isDigit() }) duration = it },
                    modifier = Modifier.width(80.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let {
                                val date = Date(it)
                                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                selectedDate = formatter.format(date)
                            }
                            showDatePicker = false
                        }) { Text("Confirm") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Eisenhower Priority", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuadrantButton(1, "Q1: Urgent/Important", priorityQuadrant == 1, { priorityQuadrant = 1 }, Modifier.weight(1f))
                    QuadrantButton(2, "Q2: Strategic/Goal", priorityQuadrant == 2, { priorityQuadrant = 2 }, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuadrantButton(3, "Q3: Urgent/Busy", priorityQuadrant == 3, { priorityQuadrant = 3 }, Modifier.weight(1f))
                    QuadrantButton(4, "Q4: Low Priority", priorityQuadrant == 4, { priorityQuadrant = 4 }, Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.addTaskWithTag(name, tag, selectedDate, null, taskType, priorityQuadrant, duration.toIntOrNull() ?: 30)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).bounceClick(enabled = name.isNotBlank()) {
                    if (name.isNotBlank()) {
                        viewModel.addTaskWithTag(name, tag, selectedDate, null, taskType, priorityQuadrant, duration.toIntOrNull() ?: 30)
                        onBack()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                ),
                enabled = name.isNotBlank()
            ) {
                Text("Create Task", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(viewModel: TaskViewModel, task: TaskItem, onBack: () -> Unit) {
    var name by remember { mutableStateOf(task.name) }
    var tag by remember { mutableStateOf(task.tag ?: "") }
    var taskType by remember { mutableStateOf(task.taskType) }
    var priorityQuadrant by remember { mutableIntStateOf(task.priorityQuadrant) }
    var duration by remember { mutableStateOf(task.duration.toString()) }
    
    var selectedDate by remember { mutableStateOf(task.dueDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Task", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = "Close") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("What needs to be done?", style = MaterialTheme.typography.headlineSmall) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                ),
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = taskType == "NEED",
                    onClick = { taskType = "NEED" },
                    label = { Text("Need (Obligation)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = taskType == "WANT",
                    onClick = { taskType = "WANT" },
                    label = { Text("Want (Growth)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Category Tag", style = MaterialTheme.typography.labelLarge)
            TextField(
                value = tag,
                onValueChange = { tag = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Work, Health, Personal...") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Due: $selectedDate", modifier = Modifier.clickable { showDatePicker = true }, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Duration (mins): ", style = MaterialTheme.typography.bodyLarge)
                TextField(
                    value = duration,
                    onValueChange = { if (it.all { char -> char.isDigit() }) duration = it },
                    modifier = Modifier.width(80.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let {
                                val date = Date(it)
                                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                selectedDate = formatter.format(date)
                            }
                            showDatePicker = false
                        }) { Text("Confirm") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Eisenhower Priority", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuadrantButton(1, "Q1: Urgent/Important", priorityQuadrant == 1, { priorityQuadrant = 1 }, Modifier.weight(1f))
                    QuadrantButton(2, "Q2: Strategic/Goal", priorityQuadrant == 2, { priorityQuadrant = 2 }, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuadrantButton(3, "Q3: Urgent/Busy", priorityQuadrant == 3, { priorityQuadrant = 3 }, Modifier.weight(1f))
                    QuadrantButton(4, "Q4: Low Priority", priorityQuadrant == 4, { priorityQuadrant = 4 }, Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.updateTask(task.copy(
                            name = name,
                            tag = tag,
                            dueDate = selectedDate,
                            taskType = taskType,
                            priorityQuadrant = priorityQuadrant,
                            duration = duration.toIntOrNull() ?: 30
                        ))
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).bounceClick(enabled = name.isNotBlank()) {
                    if (name.isNotBlank()) {
                        viewModel.updateTask(task.copy(
                            name = name,
                            tag = tag,
                            dueDate = selectedDate,
                            taskType = taskType,
                            priorityQuadrant = priorityQuadrant,
                            duration = duration.toIntOrNull() ?: 30
                        ))
                        onBack()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                ),
                enabled = name.isNotBlank()
            ) {
                Text("Save Changes", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun QuadrantButton(q: Int, label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = when(q) {
        1 -> MaterialTheme.eisenhower.q1
        2 -> MaterialTheme.eisenhower.q2
        3 -> MaterialTheme.eisenhower.q3
        else -> MaterialTheme.eisenhower.q4
    }
    
    Surface(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) color else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) color else MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
            Text(
                text = label.lowercase(),
                style = MaterialTheme.typography.labelSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
