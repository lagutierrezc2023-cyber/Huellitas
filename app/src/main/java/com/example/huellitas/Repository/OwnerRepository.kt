package com.example.huellitas.repository

import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.model.OwnerSummaryRow
import kotlinx.coroutines.flow.Flow

// los dueños son usuarios con role OWNER
class OwnerRepository(private val userDao: UserDao) {

    fun observeOwners(): Flow<List<OwnerSummaryRow>> = userDao.observeOwners()

    suspend fun findByName(name: String): UserEntity? = userDao.findOwnerByName(name)
}