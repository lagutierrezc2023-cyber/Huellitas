package com.example.huellitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellitas.repository.MedicalRecordRepository
import com.example.huellitas.repository.PetRepository
import com.example.huellitas.repository.VaccinationRepository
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
    private val vaccinationRepository: VaccinationRepository
) : ViewModel() {

    private val _stats = MutableStateFlow(DashboardState())
    val stats: StateFlow<DashboardState> = _stats

    fun loadStats() {
        viewModelScope.launch {
            _stats.value = DashboardState(
                todayVisits = medicalRecordRepository.countVisitsToday(),
                patients = petRepository.observePatients().first().size,
                pendingVaccines = vaccinationRepository.countPending(),
                owners = petRepository.getOwnerOptions().size
            )
        }
    }
}