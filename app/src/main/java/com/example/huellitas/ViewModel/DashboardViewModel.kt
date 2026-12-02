package com.example.huellitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.Appointment
import com.example.huellitas.data.entity.minutesOfDay
import com.example.huellitas.repository.AppointmentRepository
import com.example.huellitas.repository.MedicalRecordRepository
import com.example.huellitas.repository.PetRepository
import com.example.huellitas.repository.VaccinationRepository
import com.example.huellitas.utils.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DashboardState(
    val todayVisits: Int = 0,
    val patients: Int = 0,
    val pendingVaccines: Int = 0,
    val owners: Int = 0
)

class DashboardViewModel(
    private val petRepository: PetRepository,
    private val medicalRecordRepository: MedicalRecordRepository,
    private val vaccinationRepository: VaccinationRepository,
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _stats = MutableStateFlow(DashboardState())
    val stats: StateFlow<DashboardState> = _stats

    // citas de hoy (sin las canceladas), ordenadas por hora
    private val _todayAppointments = MutableStateFlow<List<Appointment>>(emptyList())
    val todayAppointments: StateFlow<List<Appointment>> = _todayAppointments

    private var appointmentsJob: Job? = null

    fun loadStats() {
        viewModelScope.launch {
            _stats.value = DashboardState(
                todayVisits = medicalRecordRepository.countVisitsToday(),
                patients = petRepository.observePatients().first().size,
                pendingVaccines = vaccinationRepository.countPending(),
                owners = petRepository.getOwnerOptions().size
            )
        }

        appointmentsJob?.cancel()
        appointmentsJob = viewModelScope.launch {
            appointmentRepository.getAll().collect { list ->
                val hoy = DateUtils.formatDateLong(DateUtils.now())
                _todayAppointments.value = list
                    .filter { it.date == hoy && it.status != "Cancelled" }
                    .sortedBy { it.minutesOfDay() }
            }
        }
    }
}