package com.example.huellitas.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.model.OwnerSummaryRow
import com.example.huellitas.repository.AuthRepository
import com.example.huellitas.repository.OwnerRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val auth: AuthRepository,
    ownerRepository: OwnerRepository
) : BaseViewModel() {

    val currentUser: StateFlow<UserEntity?> = auth.currentUser.asState(null)

    // lista de dueños para la pantalla Owners del veterinario
    val owners: StateFlow<List<OwnerSummaryRow>> = ownerRepository.observeOwners().asState(emptyList())

    val savedRole: String?
        get() = auth.currentRole

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            auth.login(email, password)
                .onSuccess { user ->
                    clearError()
                    onSuccess(user.role)
                }
                .onFailure { setError(it.message ?: "Could not sign in") }
        }
    }

    fun register(name: String, email: String, phone: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            auth.registerOwner(name, email, phone, password)
                .onSuccess {
                    clearError()
                    onSuccess()
                }
                .onFailure { setError(it.message ?: "Could not create the account") }
        }
    }

    fun logout() {
        auth.logout()
    }
}