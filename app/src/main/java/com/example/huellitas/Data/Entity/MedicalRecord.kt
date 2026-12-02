package com.example.huellitas.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "medical_records", indices = [Index("petName")])
data class MedicalRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long = 0,
    val petName: String,
    val date: Long,
    val reason: String,
    val diagnosis: String,
    val treatment: String,
    val vetName: String,
    val weightKg: Double,
    val temperatureC: Double
)