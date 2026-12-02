package com.example.huellitas.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "vaccinations", indices = [Index("petName")])
data class Vaccination(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long = 0,
    val petName: String,
    val vaccineName: String,
    val dateApplied: Long,
    val nextDose: Long,
    val lotNumber: String,
    val notes: String,
    val vetName: String
)