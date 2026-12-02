package com.example.huellitas.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRole {
    const val OWNER = "OWNER"
    const val VET = "VET"
}

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val address: String = "",
    val passwordHash: String,
    val role: String = UserRole.OWNER,
    val createdAt: Long = System.currentTimeMillis()
)