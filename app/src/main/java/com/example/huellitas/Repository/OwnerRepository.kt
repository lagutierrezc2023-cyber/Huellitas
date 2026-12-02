
package com.example.huellitas.repository

import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.model.OwnerSummaryRow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// datos de un dueño + sus mascotas (pantalla Owner detail)
data class OwnerDetail(
    val owner: OwnerSummaryRow,
    val pets: List<Pet>
)

// los dueños son usuarios con role OWNER
class OwnerRepository(
    private val userDao: UserDao,
    private val petDao: PetDao
) {

    fun observeOwners(): Flow<List<OwnerSummaryRow>> = userDao.observeOwners()

    suspend fun findByName(name: String): UserEntity? = userDao.findOwnerByName(name)

    // busca el dueño y despues sus mascotas, se actualiza solo
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeOwnerDetail(name: String): Flow<OwnerDetail?> =
        userDao.observeOwnerByName(name).flatMapLatest { owner ->
            if (owner == null) flowOf(null)
            else petDao.observeByOwner(owner.id).map { pets -> OwnerDetail(owner, pets) }
        }
}