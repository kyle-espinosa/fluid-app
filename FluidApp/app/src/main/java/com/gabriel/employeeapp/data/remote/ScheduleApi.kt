package com.gabriel.employeeapp.data.remote

import com.gabriel.employeeapp.data.model.Schedule
import retrofit2.http.*

interface ScheduleApi {
    @GET("/api/schedules")
    suspend fun getSchedules(): List<Schedule>

    @POST("/api/schedules")
    suspend fun createSchedule(@Body schedule: Schedule): Schedule

    @PUT("/api/schedules/{id}")
    suspend fun updateSchedule(@Path("id") id: Int, @Body schedule: Schedule): Schedule

    @PUT("/api/schedules/{id}/toggle")
    suspend fun toggleSchedule(@Path("id") id: Int): Schedule

    @DELETE("/api/schedules/{id}")
    suspend fun deleteSchedule(@Path("id") id: Int)
}
