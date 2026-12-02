package com.example.huellitas.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val auth: AuthRepository) : BaseViewModel() {

    val currentUser: StateFlow<UserEntity?> = auth.currentUser.asState(null)

    val savedRole: String?
        get() = auth.currentRole

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            auth.login(email, password).handle { user -> onSuccess(user.role) }
        }
    }

    fun register(name: String, email: String, phone: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            auth.registerOwner(name, email, phone, password).handle { onSuccess() }
        }
    }

    fun logout() {
        auth.logout()
    }
}