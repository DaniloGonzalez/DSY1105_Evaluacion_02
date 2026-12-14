package com.example.ev2_master_martini.model

import com.example.ev2_master_martini.data.remote.dto.EventDto

data class EventManagementUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val events: List<EventDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)
