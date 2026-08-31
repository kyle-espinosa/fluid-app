package com.gabriel.employeeapp.data.model

data class TaskItem(
    val id: Int? = null,
    val name: String,
    val dueDate: String? = null,
    val startTime: String? = null, // Added for conflict detection
    val recurring: Boolean = false,
    val completed: Boolean = false,
    val tag: String? = null,
    val taskType: String = "NEED",
    val priorityQuadrant: Int = 2, // Default to Q2: Important/Not Urgent
    val duration: Int = 30,
    val userPreference: Double = 5.0,
    val recommendationReason: String? = null
)
