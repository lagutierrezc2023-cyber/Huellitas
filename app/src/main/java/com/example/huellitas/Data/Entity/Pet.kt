package com.example.huellitas.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pets",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["ownerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ownerId")]
)
data class Pet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val name: String,
    val species: String,              // "Dog", "Cat", "Bird", "Other"
    val breed: String = "",
    val ageYears: Int,
    val sex: String,                  // "Male", "Female"
    val weightKg: Double? = null,
    val color: String = "",
    val microchip: String = "",
    val notes: String = "",
    val vaccinesUpToDate: Boolean = false,
    val lastVisitAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

fun Pet.category(): String = when (species) {
    "Dog" -> "Dogs"
    "Cat" -> "Cats"
    else -> "Others"
}