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