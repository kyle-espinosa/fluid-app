package com.gabriel.employeeapp.data.remote

import com.gabriel.employeeapp.data.model.TaskItem
import retrofit2.Response
import retrofit2.http.*

interface TaskItemApi {
    @GET("/api/tasks")
    suspend fun getTasks(): List<TaskItem>

    @POST("/api/tasks")
    suspend fun createTask(@Body task: TaskItem): TaskItem

    @PUT("/api/tasks/{id}")
    suspend fun updateTask(@Path("id") id: Int, @Body task: TaskItem): TaskItem

    @DELETE("/api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int)

    @GET("/api/tasks/recommend")
    suspend fun recommendTask(@Query("availableTime") availableTime: Int): Response<TaskItem?>

    @POST("/api/tasks/recommend/accept/{id}")
    suspend fun acceptRecommendation(@Path("id") id: Int): Response<Unit>

    @POST("/api/tasks/recommend/ignore/{id}")
    suspend fun ignoreRecommendation(@Path("id") id: Int): Response<Unit>

    @POST("/api/tasks/restore/{id}")
    suspend fun restoreTask(@Path("id") id: Int): Response<Unit>
}
