package com.example.huellitas.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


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

fun Appointment.isUpcoming(): Boolean = status == "Pending" || status == "Confirmed"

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