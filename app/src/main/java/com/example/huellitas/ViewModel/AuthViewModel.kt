
package com.example.huellitas.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.model.OwnerSummaryRow
import com.example.huellitas.repository.AuthRepository
import com.example.huellitas.repository.OwnerDetail
import com.example.huellitas.repository.OwnerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val auth: AuthRepository,
    private val ownerRepository: OwnerRepository
) : BaseViewModel() {

    val currentUser: StateFlow<UserEntity?> = auth.currentUser.asState(null)

    // lista de dueños para la pantalla Owners del veterinario
    val owners: StateFlow<List<OwnerSummaryRow>> = ownerRepository.observeOwners().asState(emptyList())

    // datos de un dueño para la pantalla Owner detail
    fun ownerDetail(name: String): Flow<OwnerDetail?> = ownerRepository.observeOwnerDetail(name)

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

    // ---------- recuperar contraseña ----------

    private val _codeSent = MutableStateFlow(false)
    val codeSent: StateFlow<Boolean> = _codeSent

    private val _passwordChanged = MutableStateFlow(false)
    val passwordChanged: StateFlow<Boolean> = _passwordChanged

    // onCode recibe el codigo para mostrarlo como notificacion
    fun requestPasswordReset(email: String, onCode: (String) -> Unit) {
        viewModelScope.launch {
            auth.requestPasswordReset(email)
                .onSuccess { code ->
                    clearError()
                    _codeSent.value = true
                    onCode(code)
                }
                .onFailure { setError(it.message ?: "Could not send the code") }
        }
    }

    fun resetPassword(email: String, code: String, newPassword: String) {
        viewModelScope.launch {
            auth.resetPassword(email, code, newPassword)
                .onSuccess {
                    clearError()
                    _passwordChanged.value = true
                }
                .onFailure { setError(it.message ?: "Could not change the password") }
        }
    }

    // volver al paso 1 (usar otro correo)
    fun restartPasswordReset() {
        _codeSent.value = false
        _passwordChanged.value = false
        clearError()
    }

    // ---------- cambiar contraseña (ajustes) ----------

    fun changePassword(currentPassword: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            auth.changePassword(currentPassword, newPassword)
                .onSuccess {
                    clearError()
                    onSuccess()
                }
                .onFailure { setError(it.message ?: "Could not change the password") }
        }
    }

    fun logout() {
        auth.logout()
    }
}