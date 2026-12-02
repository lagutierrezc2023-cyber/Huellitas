package com.example.huellitas.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.model.OwnerSummaryRow
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // cambiar contraseña (recuperar contraseña y ajustes)
    @Query("UPDATE users SET passwordHash = :hash WHERE id = :id")
    suspend fun updatePassword(id: Long, hash: String)

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = 'OWNER' AND fullName = :name LIMIT 1")
    suspend fun findOwnerByName(name: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'VET'")
    suspend fun countVets(): Int

    // lista de dueños con cuantas mascotas y visitas tiene cada uno
    @Query(
        """
        SELECT u.id, u.fullName, u.email, u.phone, u.address, u.createdAt,
               (SELECT COUNT(*) FROM pets p WHERE p.ownerId = u.id) AS petsCount,
               (SELECT COUNT(*) FROM appointments a WHERE a.ownerId = u.id AND a.status = 'Completed') AS visits
        FROM users u
        WHERE u.role = 'OWNER'
        ORDER BY u.fullName
        """
    )
    fun observeOwners(): Flow<List<OwnerSummaryRow>>

    // un dueño por nombre, con sus conteos (pantalla Owner detail)
    @Query(
        """
        SELECT u.id, u.fullName, u.email, u.phone, u.address, u.createdAt,
               (SELECT COUNT(*) FROM pets p WHERE p.ownerId = u.id) AS petsCount,
               (SELECT COUNT(*) FROM appointments a WHERE a.ownerId = u.id AND a.status = 'Completed') AS visits
        FROM users u
        WHERE u.role = 'OWNER' AND u.fullName = :name
        LIMIT 1
        """
    )
    fun observeOwnerByName(name: String): Flow<OwnerSummaryRow?>
}