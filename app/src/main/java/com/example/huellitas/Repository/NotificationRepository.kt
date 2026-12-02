package com.example.huellitas.repository

import com.example.huellitas.data.entity.Notification
import com.example.huellitas.data.dao.NotificationDao
import kotlinx.coroutines.flow.Flow

class NotificationRepository(private val notificationDao: NotificationDao) {

    fun getByUser(userId: Long): Flow<List<Notification>> = notificationDao.getByUser(userId)

    fun countUnread(userId: Long): Flow<Int> = notificationDao.countUnread(userId)

    // Crea una notificación nueva (otros repositorios también pueden usarla, ej: vacunas)
    suspend fun create(userId: Long, kind: String, title: String, message: String) {
        notificationDao.insert(
            Notification(userId = userId, kind = kind, title = title, message = message)
        )
    }

    suspend fun markAsRead(id: Long) = notificationDao.markAsRead(id)

    suspend fun markAllAsRead(userId: Long) = notificationDao.markAllAsRead(userId)
}