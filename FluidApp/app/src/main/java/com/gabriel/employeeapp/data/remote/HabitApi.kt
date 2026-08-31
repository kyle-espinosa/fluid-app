package com.gabriel.employeeapp.data.remote

import com.gabriel.employeeapp.data.model.Habit
import retrofit2.http.*

interface HabitApi {
    @GET("/api/habits")
    suspend fun getHabits(): List<Habit>

    @POST("/api/habits")
    suspend fun createHabit(@Body habit: Habit): Habit

    @POST("/api/habits/{id}/track")
    suspend fun trackHabit(@Path("id") id: Int): Habit

    @PUT("/api/habits/{id}")
    suspend fun updateHabit(@Path("id") id: Int, @Body habit: Habit): Habit

    @DELETE("/api/habits/{id}")
    suspend fun deleteHabit(@Path("id") id: Int)
}
