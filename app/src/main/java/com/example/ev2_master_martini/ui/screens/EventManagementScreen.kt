package com.example.ev2_master_martini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ev2_master_martini.data.remote.dto.EventDto
import com.example.ev2_master_martini.data.remote.dto.EventRequestDto
import com.example.ev2_master_martini.model.EventManagementUiState
import com.example.ev2_master_martini.ui.components.AppTopBar
import com.example.ev2_master_martini.ui.theme.Ev2_Master_MartiniTheme

@Composable
fun EventManagementScreen(
    state: EventManagementUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCreateEvent: (EventRequestDto) -> Unit,
    onUpdateEvent: (Long, EventRequestDto) -> Unit,
    onDeleteEvent: (Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var selectedEvent by remember { mutableStateOf<EventDto?>(null) }
    var eventToDelete by remember { mutableStateOf<EventDto?>(null) }

    Scaffold(topBar = { AppTopBar(title = "Administrar eventos", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Eventos guardados en el backend", style = MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        selectedEvent = null
                        showForm = true
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !state.isSaving
                ) {
                    Text("Agregar evento")
                }
                OutlinedButton(onClick = onRefresh, enabled = !state.isLoading) {
                    Text("Actualizar")
                }
            }

            state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.successMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

            if (state.isLoading && state.events.isEmpty()) {
                CircularProgressIndicator()
            } else if (!state.isLoading && state.events.isEmpty() && state.errorMessage == null) {
                Text("Todavía no hay eventos. Agrega el primero.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.events, key = { it.id }) { event ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(event.title, style = MaterialTheme.typography.titleMedium)
                                Text("${event.eventDate} · ${event.location}")
                                Text(event.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    event.availability,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = {
                                            selectedEvent = event
                                            showForm = true
                                        },
                                        enabled = !state.isSaving
                                    ) {
                                        Text("Editar")
                                    }
                                    TextButton(
                                        onClick = { eventToDelete = event },
                                        enabled = !state.isSaving
                                    ) {
                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        EventFormDialog(
            event = selectedEvent,
            saving = state.isSaving,
            onDismiss = { showForm = false },
            onSave = { request ->
                val event = selectedEvent
                if (event == null) onCreateEvent(request)
                else onUpdateEvent(event.id, request)
                showForm = false
            }
        )
    }

    eventToDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Eliminar evento") },
            text = { Text("¿Quieres eliminar «${event.title}»?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        eventToDelete = null
                        onDeleteEvent(event.id)
                    },
                    enabled = !state.isSaving
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { eventToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EventFormDialog(
    event: EventDto?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (EventRequestDto) -> Unit
) {
    var title by remember(event) { mutableStateOf(event?.title.orEmpty()) }
    var eventDate by remember(event) { mutableStateOf(event?.eventDate.orEmpty()) }
    var location by remember(event) { mutableStateOf(event?.location.orEmpty()) }
    var description by remember(event) { mutableStateOf(event?.description.orEmpty()) }
    var availability by remember(event) { mutableStateOf(event?.availability.orEmpty()) }
    var showErrors by remember(event) { mutableStateOf(false) }
    val titleError = showErrors && title.isBlank()
    val dateError = showErrors && eventDate.isBlank()
    val locationError = showErrors && location.isBlank()
    val descriptionError = showErrors && description.isBlank()
    val availabilityError = showErrors && availability.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (event == null) "Nuevo evento" else "Editar evento") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    isError = titleError,
                    supportingText = { if (titleError) Text("El título es obligatorio.") }
                )
                OutlinedTextField(
                    value = eventDate,
                    onValueChange = { eventDate = it },
                    label = { Text("Fecha") },
                    isError = dateError,
                    supportingText = { if (dateError) Text("La fecha es obligatoria.") }
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lugar") },
                    isError = locationError,
                    supportingText = { if (locationError) Text("El lugar es obligatorio.") }
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    isError = descriptionError,
                    supportingText = { if (descriptionError) Text("La descripción es obligatoria.") },
                    minLines = 2
                )
                OutlinedTextField(
                    value = availability,
                    onValueChange = { availability = it },
                    label = { Text("Disponibilidad") },
                    isError = availabilityError,
                    supportingText = {
                        if (availabilityError) Text("Indica si hay cupos o el estado del evento.")
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    if (title.isNotBlank() && eventDate.isNotBlank() && location.isNotBlank() &&
                        description.isNotBlank() && availability.isNotBlank()
                    ) {
                        onSave(
                            EventRequestDto(
                                title = title.trim(),
                                eventDate = eventDate.trim(),
                                location = location.trim(),
                                description = description.trim(),
                                availability = availability.trim()
                            )
                        )
                    }
                },
                enabled = !saving
            ) {
                Text(if (saving) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Cancelar")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun EventManagementScreenPreview() {
    Ev2_Master_MartiniTheme {
        EventManagementScreen(
            state = EventManagementUiState(
                isLoading = false,
                events = listOf(
                    EventDto(
                        id = 1,
                        title = "Taller de chocolatería",
                        eventDate = "15 de noviembre",
                        location = "Santiago",
                        description = "Taller para aprender técnicas de chocolate.",
                        availability = "Cupos disponibles"
                    )
                )
            ),
            onBack = {},
            onRefresh = {},
            onCreateEvent = {},
            onUpdateEvent = { _, _ -> },
            onDeleteEvent = {}
        )
    }
}
