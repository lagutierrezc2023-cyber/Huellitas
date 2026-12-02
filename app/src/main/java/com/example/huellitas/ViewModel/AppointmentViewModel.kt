package com.example.huellitas.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.Appointment
import com.example.huellitas.repository.AppointmentRepository
import com.example.huellitas.repository.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppointmentViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val notificationRepository: NotificationRepository
) : BaseViewModel() {

    // Lista de citas que se muestra en pantalla (del dueño o de todos)
    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    // Horas ocupadas del día elegido al agendar
    private val _takenTimes = MutableStateFlow<Set<String>>(emptySet())
    val takenTimes: StateFlow<Set<String>> = _takenTimes

    // Cita abierta en la pantalla de detalle
    private val _selected = MutableStateFlow<Appointment?>(null)
    val selected: StateFlow<Appointment?> = _selected

    private var listJob: Job? = null

    // Citas de un dueño
    fun loadOwnerAppointments(ownerId: Long) {
        listJob?.cancel()
        _appointments.value = emptyList()
        listJob = viewModelScope.launch {
            appointmentRepository.getByOwner(ownerId).collect { _appointments.value = it }
        }
    }

    // Todas las citas (agenda del veterinario)
    fun loadAllAppointments() {
        listJob?.cancel()
        _appointments.value = emptyList()
        listJob = viewModelScope.launch {
            appointmentRepository.getAll().collect { _appointments.value = it }
        }
    }

    fun loadTakenTimes(date: String) {
        viewModelScope.launch {
            _takenTimes.value = appointmentRepository.getTakenTimes(date).toSet()
        }
    }

    fun loadAppointment(id: Long) {
        _selected.value = null
        viewModelScope.launch {
            _selected.value = appointmentRepository.getById(id)
        }
    }

    // Agenda una cita nueva y crea la notificación para el dueño
    fun bookAppointment(
        ownerId: Long,
        petId: Long,
        petName: String,
        ownerName: String,
        reason: String,
        date: String,
        time: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        launchSafe {
            // Verifico de nuevo que la hora siga libre
            if (time in appointmentRepository.getTakenTimes(date)) {
                setError("That time was just taken, please choose another one")
                return@launchSafe
            }
            val appointment = Appointment(
                ownerId = ownerId,
                petId = petId,
                petName = petName,
                ownerName = ownerName,
                reason = reason,
                date = date,
                time = time,
                notes = notes
            )
            appointmentRepository.insert(appointment)
            notificationRepository.create(
                userId = ownerId,
                kind = "APPOINTMENT",
                title = "Appointment requested",
                message = "$petName — $reason on $date at $time."
            )
            onSuccess()
        }
    }

    fun confirmAppointment(appointment: Appointment) {
        changeStatus(appointment, "Confirmed", "Appointment confirmed")
    }

    fun cancelAppointment(appointment: Appointment) {
        changeStatus(appointment, "Cancelled", "Appointment cancelled")
    }

    fun completeAppointment(appointment: Appointment) {
        changeStatus(appointment, "Completed", "Appointment completed")
    }

    private fun changeStatus(appointment: Appointment, status: String, title: String) {
        launchSafe {
            appointmentRepository.updateStatus(appointment.id, status)
            notificationRepository.create(
                userId = appointment.ownerId,
                kind = "APPOINTMENT",
                title = title,
                message = "${appointment.petName} — ${appointment.reason} on ${appointment.date} at ${appointment.time}."
            )
            // Actualizo la cita abierta en el detalle
            if (_selected.value?.id == appointment.id) {
                _selected.value = appointment.copy(status = status)
            }
        }
    }
}