package com.example.ev2_master_martini.data.remote

import com.example.ev2_master_martini.data.remote.dto.EventDto
import com.example.ev2_master_martini.data.remote.dto.EventRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EventApiService {

    @GET("api/eventos")
    suspend fun getEvents(): List<EventDto>

    @GET("api/eventos/{id}")
    suspend fun getEvent(@Path("id") id: Long): EventDto

    @POST("api/eventos")
    suspend fun createEvent(@Body event: EventRequestDto): EventDto

    @PUT("api/eventos/{id}")
    suspend fun updateEvent(
        @Path("id") id: Long,
        @Body event: EventRequestDto
    ): EventDto

    @DELETE("api/eventos/{id}")
    suspend fun deleteEvent(@Path("id") id: Long)
}
