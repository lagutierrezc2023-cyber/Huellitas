package com.vetclinic.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla de citas.
 * status puede ser: "Pending", "Confirmed", "Completed" o "Cancelled".
 * Guardo el nombre de la mascota y del dueño directamente para no depender de las otras tablas.
 */
@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val petId: Long,
    val petName: String,
    val ownerName: String,
    val reason: String,
    val date: String,          // formato "MMM dd, yyyy" (ej: Nov 05, 2026)
    val time: String,          // formato "10:00 AM"
    val notes: String = "",
    val vetName: String = "Dr. Martínez",
    val status: String = "Pending"
)

// Una cita es próxima si está pendiente o confirmada
fun Appointment.isUpcoming(): Boolean = status == "Pending" || status == "Confirmed"

// Convierte "02:30 PM" a minutos del día para poder ordenar las citas
fun Appointment.minutesOfDay(): Int {
    return try {
        val parts = time.split(" ")
        val hm = parts[0].split(":")
        var hour = hm[0].toInt() % 12
        if (parts.getOrNull(1) == "PM") hour += 12
        hour * 60 + hm[1].toInt()
    } catch (e: Exception) {
        0
    }
}
