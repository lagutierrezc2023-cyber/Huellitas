package com.example.huellitas.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.huellitas.data.entity.Notification
import com.example.huellitas.repository.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : BaseViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount

    private var listJob: Job? = null
    private var countJob: Job? = null

    // Carga las notificaciones del usuario que inició sesión
    fun load(userId: Long) {
        listJob?.cancel()
        countJob?.cancel()
        _notifications.value = emptyList()
        listJob = viewModelScope.launch {
            notificationRepository.getByUser(userId).collect { _notifications.value = it }
        }
        countJob = viewModelScope.launch {
            notificationRepository.countUnread(userId).collect { _unreadCount.value = it }
        }
    }

    fun markAsRead(id: Long) {
        launchSafe { notificationRepository.markAsRead(id) }
    }

    fun markAllAsRead(userId: Long) {
        launchSafe { notificationRepository.markAllAsRead(userId) }
    }
}