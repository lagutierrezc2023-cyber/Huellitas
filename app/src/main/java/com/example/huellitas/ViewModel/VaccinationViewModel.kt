package com.example.huellitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.Vaccination
import com.example.huellitas.repository.VaccinationRepository
import com.example.huellitas.utils.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class VaccinationViewModel(
    private val repository: VaccinationRepository
) : ViewModel() {

    private val _vaccines = MutableStateFlow<List<Vaccination>>(emptyList())
    val vaccines: StateFlow<List<Vaccination>> = _vaccines

    private var loadJob: Job? = null
    private var saving = false

    fun loadVaccines(petName: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            repository.getVaccinesByPet(petName).collect { list ->
                _vaccines.value = list
            }
        }
    }

    fun saveVaccination(
        petName: String,
        ownerName: String,
        vaccineName: String,
        dateApplied: String,
        nextDose: String,
        lotNumber: String,
        notes: String,
        vetName: String,
        onSaved: () -> Unit
    ) {
        if (saving) return
        saving = true

        val vaccination = Vaccination(
            petName = petName,
            vaccineName = vaccineName,
            dateApplied = parseDate(dateApplied, DateUtils.now()),
            nextDose = parseDate(nextDose, 0L),
            lotNumber = lotNumber.trim(),
            notes = notes.trim(),
            vetName = vetName
        )

        viewModelScope.launch {
            repository.addVaccination(vaccination, ownerName).onSuccess { onSaved() }
            saving = false
        }
    }


    private fun parseDate(text: String, default: Long): Long {
        return try {
            SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH).parse(text.trim())?.time ?: default
        } catch (e: Exception) {
            default
        }
    }
}