package com.example.huellitas.data.session

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Session(val userId: Long, val role: String)

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(leerSesion())
    val session: StateFlow<Session?> = _session

    val currentUserId: Long
        get() = _session.value?.userId ?: -1L

    fun login(userId: Long, role: String) {
        prefs.edit().putLong("userId", userId).putString("role", role).apply()
        _session.value = Session(userId, role)
    }

    fun logout() {
        prefs.edit().clear().apply()
        _session.value = null
    }

    private fun leerSesion(): Session? {
        val id = prefs.getLong("userId", -1L)
        val role = prefs.getString("role", null)
        if (id <= 0 || role == null) return null
        return Session(id, role)
    }
}