package com.example.huellitas.data.model

import androidx.room.Embedded
import com.example.huellitas.data.entity.Pet

data class PetWithOwner(
    @Embedded val pet: Pet,
    val ownerName: String
)

data class OwnerOption(
    val id: Long,
    val name: String
)

data class OwnerSummaryRow(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val address: String,
    val createdAt: Long,
    val petsCount: Int,
    val visits: Int
)