package com.example.huellitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.MedicalRecord
import com.example.huellitas.repository.MedicalRecordRepository
import com.example.huellitas.utils.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedicalRecordViewModel(
    private val repository: MedicalRecordRepository
) : ViewModel() {

    private val _records = MutableStateFlow<List<MedicalRecord>>(emptyList())
    val records: StateFlow<List<MedicalRecord>> = _records

    private var loadJob: Job? = null
    private var saving = false

    fun loadRecords(petName: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            repository.getRecordsByPet(petName).collect { list ->
                _records.value = list
            }
        }
    }

    fun saveConsultation(
        petName: String,
        ownerName: String,
        reason: String,
        weight: String,
        temperature: String,
        diagnosis: String,
        treatment: String,
        vetName: String,
        onSaved: () -> Unit
    ) {
        if (saving) return
        saving = true

        val record = MedicalRecord(
            petName = petName,
            date = DateUtils.now(),
            reason = reason,
            diagnosis = diagnosis.trim(),
            treatment = treatment.trim(),
            vetName = vetName,
            weightKg = weight.trim().toDoubleOrNull() ?: 0.0,
            temperatureC = temperature.trim().toDoubleOrNull() ?: 0.0
        )

        viewModelScope.launch {
            repository.addConsultation(record, ownerName).onSuccess { onSaved() }
            saving = false
        }
    }
}