package com.example.huellitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.model.OwnerOption
import com.example.huellitas.data.model.PetWithOwner
import com.example.huellitas.repository.PetInput
import com.example.huellitas.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetViewModelo(private val repository: PetRepository) : ViewModel() {

    val myPets: StateFlow<List<Pet>> = repository.observeMyPets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val patients: StateFlow<List<PetWithOwner>> = repository.observePatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _owners = MutableStateFlow<List<OwnerOption>>(emptyList())
    val owners: StateFlow<List<OwnerOption>> = _owners.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun observeMyPet(name: String): Flow<Pet?> = repository.observeMyPetByName(name)

    fun loadOwners() {
        viewModelScope.launch { _owners.value = repository.getOwnerOptions() }
    }

    fun addMyPet(input: PetInput, onSuccess: () -> Unit = {}) {
        save(onSuccess) { repository.addMyPet(input) }
    }

    fun registerPet(ownerName: String, input: PetInput, onSuccess: () -> Unit = {}) {
        val owner = _owners.value.firstOrNull { it.name == ownerName }
        if (owner == null) {
            _error.value = "Select a valid owner"
            return
        }
        save(onSuccess) { repository.registerPetForOwner(owner.id, input) }
    }

    fun clearError() {
        _error.value = null
    }

    private fun save(onSuccess: () -> Unit, block: suspend () -> Result<Long>) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            block()
                .onSuccess { onSuccess() }
                .onFailure { _error.value = it.message ?: "Could not save the pet" }
            _isSaving.value = false
        }
    }
}