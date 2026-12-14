package com.example.ev2_master_martini.data

import com.example.ev2_master_martini.data.remote.EventApiService
import com.example.ev2_master_martini.data.remote.dto.EventDto
import com.example.ev2_master_martini.data.remote.dto.EventRequestDto

class EventsApiRepository(
    private val api: EventApiService
) {
    suspend fun getEvents(): List<EventDto> = api.getEvents()

    suspend fun createEvent(event: EventRequestDto): EventDto =
        api.createEvent(event)

    suspend fun updateEvent(id: Long, event: EventRequestDto): EventDto =
        api.updateEvent(id, event)

    suspend fun deleteEvent(id: Long) {
        api.deleteEvent(id)
    }
}
