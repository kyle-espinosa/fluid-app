package com.gabriel.employeeapp.data.repository

import com.gabriel.employeeapp.data.model.TaskItem
import com.gabriel.employeeapp.data.remote.TaskItemApi
import com.gabriel.employeeapp.domain.repository.TaskItemRepository

class TaskItemRepositoryImpl(
    private val api: TaskItemApi
) : TaskItemRepository {
    override suspend fun getTasksAndHabits(): List<TaskItem> {
        return api.getTasks()
    }
}
