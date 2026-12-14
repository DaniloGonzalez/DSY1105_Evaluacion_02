package com.example.ev2_master_martini.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: Long,
    val title: String,
    val eventDate: String,
    val location: String,
    val description: String,
    val availability: String
)

@Serializable
data class EventRequestDto(
    val title: String,
    val eventDate: String,
    val location: String,
    val description: String,
    val availability: String
)
