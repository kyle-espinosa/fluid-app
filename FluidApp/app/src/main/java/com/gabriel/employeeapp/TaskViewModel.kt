package com.gabriel.employeeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.employeeapp.data.model.TaskItem
import com.gabriel.employeeapp.data.remote.ApiResult
import com.gabriel.employeeapp.data.remote.TaskItemApi
import com.gabriel.employeeapp.data.remote.safeApiCall
import com.gabriel.employeeapp.di.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<TaskItem>>(emptyList())
    val tasks: StateFlow<List<TaskItem>> get() = _tasks

    private val _recommendedTask = MutableStateFlow<TaskItem?>(null)
    val recommendedTask: StateFlow<TaskItem?> get() = _recommendedTask

    private val _habits = MutableStateFlow<List<com.gabriel.employeeapp.data.model.Habit>>(emptyList())
    val habits: StateFlow<List<com.gabriel.employeeapp.data.model.Habit>> get() = _habits

    private val _schedules = MutableStateFlow<List<com.gabriel.employeeapp.data.model.Schedule>>(emptyList())
    val schedules: StateFlow<List<com.gabriel.employeeapp.data.model.Schedule>> get() = _schedules

    sealed class UiState<out T> {
        object Loading : UiState<Nothing>()
        data class Success<T>(val data: T) : UiState<T>()
        data class Error(val message: String) : UiState<Nothing>()
    }

    private val _uiEvents = MutableStateFlow<String?>(null)
    val uiEvents = _uiEvents.asStateFlow()

    private var recentlyDeletedTask: TaskItem? = null

    fun clearEvent() { _uiEvents.value = null }

    // Statistics for Life Balance
    private val _taskDistribution = MutableStateFlow<Map<String, Float>>(emptyMap())
    val taskDistribution: StateFlow<Map<String, Float>> get() = _taskDistribution

    private val _quadrantDistribution = MutableStateFlow<Map<Int, Float>>(emptyMap())
    val quadrantDistribution: StateFlow<Map<Int, Float>> get() = _quadrantDistribution
    
    private val taskApi = RetrofitClient.instance.create(TaskItemApi::class.java)
    private val habitApi = RetrofitClient.instance.create(com.gabriel.employeeapp.data.remote.HabitApi::class.java)
    private val scheduleApi = RetrofitClient.instance.create(com.gabriel.employeeapp.data.remote.ScheduleApi::class.java)

    // Unified Flow for Home page
    val flowItems: StateFlow<UiState<List<Any>>> = combine(_tasks, _habits, _schedules) { tasks, habits, schedules ->
        val allItems = mutableListOf<Any>()
        // Filter out completed tasks and habits for the Flow view
        allItems.addAll(tasks.filter { !it.completed })
        allItems.addAll(habits.filter { !it.completed })
        allItems.addAll(schedules)
        UiState.Success(allItems)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    init {
        refreshAll()
    }

    fun refreshAll() {
        fetchTasks()
        fetchHabits()
        fetchSchedules()
    }

    fun fetchHabits() {
        viewModelScope.launch {
            when (val result = safeApiCall { habitApi.getHabits() }) {
                is ApiResult.Success -> {
                    _habits.value = result.data ?: emptyList()
                }
                else -> {}
            }
        }
    }

    fun fetchSchedules() {
        viewModelScope.launch {
            when (val result = safeApiCall { scheduleApi.getSchedules() }) {
                is ApiResult.Success -> {
                    _schedules.value = result.data ?: emptyList()
                }
                else -> {}
            }
        }
    }

    fun fetchTasks() {
        viewModelScope.launch {
            when (val result = safeApiCall { taskApi.getTasks() }) {
                is ApiResult.Success -> {
                    val taskList = result.data ?: emptyList()
                    _tasks.value = taskList
                    calculateDistribution(taskList)
                }
                else -> {}
            }
        }
    }

    private fun calculateDistribution(tasks: List<TaskItem>) {
        if (tasks.isEmpty()) {
            _taskDistribution.value = emptyMap()
            _quadrantDistribution.value = emptyMap()
            return
        }
        val total = tasks.size.toFloat()
        val needs = tasks.count { it.taskType == "NEED" }.toFloat()
        val wants = tasks.count { it.taskType == "WANT" }.toFloat()
        
        _taskDistribution.value = mapOf(
            "Needs" to (needs / total),
            "Wants" to (wants / total)
        )

        val q1 = tasks.count { it.priorityQuadrant == 1 }.toFloat()
        val q2 = tasks.count { it.priorityQuadrant == 2 }.toFloat()
        val q3 = tasks.count { it.priorityQuadrant == 3 }.toFloat()
        val q4 = tasks.count { it.priorityQuadrant == 4 }.toFloat()

        _quadrantDistribution.value = mapOf(
            1 to (q1 / total),
            2 to (q2 / total),
            3 to (q3 / total),
            4 to (q4 / total)
        )
    }

    // --- Optimistic UI Updates ---

    fun toggleTask(task: TaskItem) {
        val originalTasks = _tasks.value
        val updatedTask = task.copy(completed = !task.completed)
        
        // Optimistic update
        _tasks.value = originalTasks.map { if (it.id == task.id) updatedTask else it }

        viewModelScope.launch {
            when (val result = safeApiCall { task.id?.let { taskApi.updateTask(it, updatedTask) } }) {
                is ApiResult.Error -> {
                    // Rollback
                    _tasks.value = originalTasks
                    _uiEvents.value = "Failed to update task: ${result.message}"
                }
                else -> {
                    fetchTasks() // Refresh to sync with server
                }
            }
        }
    }

    fun deleteTask(id: Int) {
        val originalTasks = _tasks.value
        val taskToDelete = originalTasks.find { it.id == id }
        recentlyDeletedTask = taskToDelete
        
        // Optimistic update
        _tasks.value = originalTasks.filter { it.id != id }

        viewModelScope.launch {
            when (val result = safeApiCall { taskApi.deleteTask(id) }) {
                is ApiResult.Error -> {
                    // Rollback
                    _tasks.value = originalTasks
                    _uiEvents.value = "Failed to delete task: ${result.message}"
                }
                else -> {
                    _uiEvents.value = "Task deleted|UNDO_DELETE|$id" 
                }
            }
        }
    }
    
    fun restoreTask(id: Int) {
        val taskToRestore = recentlyDeletedTask
        if (taskToRestore != null && taskToRestore.id == id) {
            viewModelScope.launch {
                when (val result = safeApiCall { taskApi.createTask(taskToRestore) }) {
                    is ApiResult.Success -> {
                        fetchTasks()
                        recentlyDeletedTask = null
                    }
                    is ApiResult.Error -> {
                        _uiEvents.value = "Failed to restore task: ${result.message}"
                    }
                    else -> {}
                }
            }
        } else {
            fetchTasks()
        }
    }

    fun updateTask(task: TaskItem) {
        viewModelScope.launch {
            task.id?.let {
                when (val result = safeApiCall { taskApi.updateTask(it, task) }) {
                    is ApiResult.Error -> _uiEvents.value = "Error: ${result.message}"
                    else -> fetchTasks()
                }
            }
        }
    }

    fun addTaskWithTag(name: String, tag: String, dueDate: String?, startTime: String?, taskType: String, priorityQuadrant: Int, duration: Int) {
        viewModelScope.launch {
            val newTask = TaskItem(
                name = name,
                tag = tag,
                dueDate = if (dueDate == "Select Date") null else dueDate,
                startTime = if (startTime.isNullOrBlank()) null else startTime,
                taskType = taskType,
                priorityQuadrant = priorityQuadrant,
                duration = duration,
                recurring = false,
                completed = false
            )
            when (val result = safeApiCall { taskApi.createTask(newTask) }) {
                is ApiResult.Error -> _uiEvents.value = "Error: ${result.message}"
                else -> fetchTasks()
            }
        }
    }

    fun getRecommendation(availableTime: Int) {
        viewModelScope.launch {
            when (val result = safeApiCall { taskApi.recommendTask(availableTime) }) {
                is ApiResult.Success -> {
                    val recommended = result.data?.body()
                    _recommendedTask.value = recommended
                    if (recommended == null) {
                        _uiEvents.value = "No suitable tasks found for ${availableTime} mins."
                    }
                    // Trigger a general refresh to ensure UI is in sync
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiEvents.value = "Recommendation failed: ${result.message}"
                }
                else -> {}
            }
        }
    }

    fun acceptRecommendation(id: Int) {
        viewModelScope.launch {
            when (val result = safeApiCall { taskApi.acceptRecommendation(id) }) {
                is ApiResult.Success -> {
                    _recommendedTask.value = null
                    fetchTasks()
                }
                is ApiResult.Error -> _uiEvents.value = "Failed to accept: ${result.message}"
                else -> {}
            }
        }
    }

    fun addHabit(name: String, frequency: Int, category: String) {
        viewModelScope.launch {
            try {
                habitApi.createHabit(com.gabriel.employeeapp.data.model.Habit(name = name, frequencyPerWeek = frequency, category = category))
                fetchHabits()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun trackHabit(id: Int) {
        val originalHabits = _habits.value
        _habits.value = originalHabits.map { 
            if (it.id == id) it.copy(completed = true, remainingThisWeek = (it.remainingThisWeek - 1).coerceAtLeast(0)) else it 
        }

        viewModelScope.launch {
            when (val result = safeApiCall { habitApi.trackHabit(id) }) {
                is ApiResult.Error -> {
                    _habits.value = originalHabits
                    _uiEvents.value = "Failed to track habit: ${result.message}"
                }
                else -> fetchHabits()
            }
        }
    }

    fun deleteHabit(id: Int) {
        viewModelScope.launch {
            when (val result = safeApiCall { habitApi.deleteHabit(id) }) {
                is ApiResult.Error -> _uiEvents.value = "Failed to delete habit: ${result.message}"
                else -> fetchHabits()
            }
        }
    }

    fun deleteSchedule(id: Int) {
        viewModelScope.launch {
            when (val result = safeApiCall { scheduleApi.deleteSchedule(id) }) {
                is ApiResult.Error -> _uiEvents.value = "Failed to delete schedule: ${result.message}"
                else -> fetchSchedules()
            }
        }
    }

    fun addSchedule(name: String, start: String, end: String, day: String) {
        viewModelScope.launch {
            try {
                scheduleApi.createSchedule(com.gabriel.employeeapp.data.model.Schedule(name = name, startTime = start, endTime = end, dayOfWeek = day))
                fetchSchedules()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleSchedule(id: Int) {
        val originalSchedules = _schedules.value
        _schedules.value = originalSchedules.map {
            if (it.id == id) it.copy(completed = !it.completed) else it
        }

        viewModelScope.launch {
            when (val result = safeApiCall { scheduleApi.toggleSchedule(id) }) {
                is ApiResult.Error -> {
                    _schedules.value = originalSchedules
                    _uiEvents.value = "Failed to toggle schedule: ${result.message}"
                }
                else -> fetchSchedules()
            }
        }
    }

    fun updateSchedule(schedule: com.gabriel.employeeapp.data.model.Schedule) {
        viewModelScope.launch {
            schedule.id?.let {
                when (val result = safeApiCall { scheduleApi.updateSchedule(it, schedule) }) {
                    is ApiResult.Error -> _uiEvents.value = "Error: ${result.message}"
                    else -> fetchSchedules()
                }
            }
        }
    }

    fun updateHabit(habit: com.gabriel.employeeapp.data.model.Habit) {
        viewModelScope.launch {
            habit.id?.let {
                when (val result = safeApiCall { habitApi.updateHabit(it, habit) }) {
                    is ApiResult.Error -> _uiEvents.value = "Error: ${result.message}"
                    else -> fetchHabits()
                }
            }
        }
    }
}
