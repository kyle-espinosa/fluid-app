package com.gabriel.employeeapp.domain.repository

import com.gabriel.employeeapp.data.model.TaskItem

interface TaskItemRepository {
    suspend fun getTasksAndHabits(): List<TaskItem>
}
