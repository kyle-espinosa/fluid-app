package com.gabriel.employeeapp.data.model

import java.util.Date

data class Habit(
    val id: Int? = null,
    val name: String,
    val frequencyPerWeek: Int,
    val totalCompletions: Int = 0,
    val lastCompletedDate: Date? = null,
    val category: String? = null,
    val completed: Boolean = false,
    val remainingThisWeek: Int = 0,
    val completionLogs: List<Date> = emptyList()
)
