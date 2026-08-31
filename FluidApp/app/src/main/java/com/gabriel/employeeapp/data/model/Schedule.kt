package com.gabriel.employeeapp.data.model

data class Schedule(
    val id: Int? = null,
    val name: String,
    val startTime: String, // String for easier JSON handling of LocalTime
    val endTime: String,
    val dayOfWeek: String,
    val completed: Boolean = false
)
