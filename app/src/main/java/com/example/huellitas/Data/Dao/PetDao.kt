package com.example.huellitas.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.model.OwnerOption
import com.example.huellitas.data.model.PetWithOwner
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {

    @Insert
    suspend fun insert(pet: Pet): Long

    @Update
    suspend fun update(pet: Pet)

    @Delete
    suspend fun delete(pet: Pet)

    @Query("SELECT * FROM pets WHERE id = :id")
    suspend fun getById(id: Long): Pet?

    @Query("SELECT * FROM pets WHERE id = :id")
    fun observeById(id: Long): Flow<Pet?>

    @Query("SELECT * FROM pets WHERE ownerId = :ownerId AND name = :name COLLATE NOCASE LIMIT 1")
    fun observeByOwnerAndName(ownerId: Long, name: String): Flow<Pet?>

    @Query("SELECT COUNT(*) FROM pets WHERE ownerId = :ownerId AND name = :name COLLATE NOCASE")
    suspend fun countByOwnerAndName(ownerId: Long, name: String): Int

    @Query("SELECT * FROM pets WHERE ownerId = :ownerId ORDER BY name COLLATE NOCASE")
    fun observeByOwner(ownerId: Long): Flow<List<Pet>>

    @Query("SELECT * FROM pets WHERE ownerId = :ownerId ORDER BY name COLLATE NOCASE")
    suspend fun getByOwner(ownerId: Long): List<Pet>

    @Query(
        """
        SELECT pets.*, users.fullName AS ownerName
        FROM pets
        INNER JOIN users ON users.id = pets.ownerId
        ORDER BY pets.name COLLATE NOCASE
        """
    )
    fun observeAllWithOwner(): Flow<List<PetWithOwner>>

    @Query("SELECT COUNT(*) FROM pets")
    fun observeCount(): Flow<Int>

    @Query("SELECT id, fullName AS name FROM users WHERE role = 'OWNER' ORDER BY fullName COLLATE NOCASE")
    suspend fun getOwnerOptions(): List<OwnerOption>

    @Query("UPDATE pets SET vaccinesUpToDate = :upToDate WHERE id = :petId")
    suspend fun updateVaccinesUpToDate(petId: Long, upToDate: Boolean)

    @Query("UPDATE pets SET lastVisitAt = :visitAt WHERE id = :petId")
    suspend fun updateLastVisit(petId: Long, visitAt: Long)
}