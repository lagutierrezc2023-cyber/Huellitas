package com.example.huellitas.repository

import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.entity.UserRole
import com.example.huellitas.data.session.PasswordHasher
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.utils.AppException
import com.example.huellitas.utils.ValidationUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) {

    // usuario logueado, se actualiza solo
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = session.session.flatMapLatest { s ->
        if (s == null) flowOf(null) else userDao.observeById(s.userId)
    }

    val currentRole: String?
        get() = session.session.value?.role

    // codigos de recuperacion pendientes: correo -> codigo (solo viven mientras la app este abierta)
    private data class ResetCode(val code: String, val expiresAt: Long)
    private val resetCodes = mutableMapOf<String, ResetCode>()

    suspend fun login(email: String, password: String): Result<UserEntity> = runCatching {
        if (email.isBlank() || password.isBlank()) throw AppException("Enter your email and password")

        val user = userDao.findByEmail(email.trim())
            ?: throw AppException("No account found with that email")

        if (!PasswordHasher.verify(password, user.passwordHash)) throw AppException("Incorrect password")

        session.login(user.id, user.role)
        user
    }

    suspend fun registerOwner(name: String, email: String, phone: String, password: String): Result<UserEntity> =
        runCatching {
            val correo = email.trim().lowercase()

            ValidationUtils.validatePersonName(name)?.let { throw AppException(it) }
            ValidationUtils.validateEmail(correo)?.let { throw AppException(it) }
            ValidationUtils.validatePhone(phone)?.let { throw AppException(it) }
            ValidationUtils.validatePassword(password)?.let { throw AppException(it) }
            if (userDao.findByEmail(correo) != null) throw AppException("That email is already registered")

            val user = UserEntity(
                fullName = name.trim(),
                email = correo,
                phone = phone.trim(),
                passwordHash = PasswordHasher.hash(password),
                role = UserRole.OWNER
            )
            val id = userDao.insert(user)
            session.login(id, UserRole.OWNER)
            user.copy(id = id)
        }

    // paso 1 de recuperar contraseña: genera un codigo de 6 digitos para ese correo
    suspend fun requestPasswordReset(email: String): Result<String> = runCatching {
        val correo = email.trim().lowercase()
        ValidationUtils.validateEmail(correo)?.let { throw AppException(it) }
        userDao.findByEmail(correo) ?: throw AppException("No account found with that email")

        val code = (100000..999999).random().toString()
        resetCodes[correo] = ResetCode(code, System.currentTimeMillis() + 10 * 60 * 1000) // 10 minutos
        code
    }

    // paso 2: revisa el codigo y guarda la nueva contraseña
    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> = runCatching {
        val correo = email.trim().lowercase()
        val saved = resetCodes[correo] ?: throw AppException("Request a new code")

        if (System.currentTimeMillis() > saved.expiresAt) {
            resetCodes.remove(correo)
            throw AppException("The code expired, request a new one")
        }
        if (code.trim() != saved.code) throw AppException("Incorrect code")
        ValidationUtils.validatePassword(newPassword)?.let { throw AppException(it) }

        val user = userDao.findByEmail(correo) ?: throw AppException("No account found with that email")
        userDao.updatePassword(user.id, PasswordHasher.hash(newPassword))
        resetCodes.remove(correo)
    }

    // cambiar contraseña desde Ajustes (ya con sesion iniciada)
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = runCatching {
        val user = userDao.getById(session.currentUserId)
            ?: throw AppException("Your session expired, please sign in again")

        if (!PasswordHasher.verify(currentPassword, user.passwordHash)) {
            throw AppException("Current password is incorrect")
        }
        ValidationUtils.validatePassword(newPassword)?.let { throw AppException(it) }
        if (currentPassword == newPassword) throw AppException("The new password must be different")

        userDao.updatePassword(user.id, PasswordHasher.hash(newPassword))
    }

    fun logout() {
        session.logout()
    }

    // si el usuario guardado ya no existe (se borro la bd) cierra la sesion
    suspend fun validateSession() {
        val s = session.session.value ?: return
        if (userDao.getById(s.userId) == null) session.logout()
    }

    // crea el veterinario de prueba la primera vez
    // correo: laura.gomez@clinic.com  clave: huellitas123
    suspend fun ensureDefaultVet() {
        if (userDao.countVets() > 0) return
        userDao.insert(
            UserEntity(
                fullName = "Laura Gómez",
                email = "laura.gomez@clinic.com",
                phone = "+57 300 000 0000",
                passwordHash = PasswordHasher.hash("huellitas123"),
                role = UserRole.VET
            )
        )
    }
}