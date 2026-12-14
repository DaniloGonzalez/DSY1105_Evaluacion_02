package com.example.ev2_master_martini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ev2_master_martini.data.EventsApiRepository
import com.example.ev2_master_martini.data.remote.dto.EventRequestDto
import com.example.ev2_master_martini.model.EventManagementUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventManagementViewModel(
    private val eventsRepository: EventsApiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventManagementUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val events = eventsRepository.getEvents()
                _uiState.update {
                    it.copy(isLoading = false, events = events, errorMessage = null)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudieron cargar los eventos. Revisa que Spring Boot y XAMPP estén activos."
                    )
                }
            }
        }
    }

    fun createEvent(event: EventRequestDto) {
        mutate("Evento creado") { eventsRepository.createEvent(event) }
    }

    fun updateEvent(id: Long, event: EventRequestDto) {
        mutate("Evento actualizado") { eventsRepository.updateEvent(id, event) }
    }

    fun deleteEvent(id: Long) {
        mutate("Evento eliminado") { eventsRepository.deleteEvent(id) }
    }

    private fun mutate(message: String, operation: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null, successMessage = null)
            }
            try {
                operation()
                val events = eventsRepository.getEvents()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        events = events,
                        errorMessage = null,
                        successMessage = message
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "No se pudo completar la operación. Revisa los datos y que el backend esté disponible."
                    )
                }
            }
        }
    }
}
