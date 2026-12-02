package com.vetclinic.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla de notificaciones.
 * kind puede ser: "APPOINTMENT", "VACCINE", "REMINDER" o "GENERAL".
 */
@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val kind: String,
    val title: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
