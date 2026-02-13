package com.ProjV.services

import com.ProjV.data.UsersDAO
import com.ProjV.domain.UsersDTO
import com.ProjV.domain.request.LoginRequest
import com.ProjV.domain.request.RegisterRequest
import com.ProjV.domain.request.UpdateUserRequest
import com.ProjV.security.PasswordManager
import com.ProjV.data.Role
import java.time.LocalDateTime

object UsersService {

    /**
     * Register a new user
     */
    fun register(req: RegisterRequest): UsersDTO? {
        // 1. Check if already exists
        if (UsersDAO.seleccionarPorEmail(req.email) != null) return null

        // 2. Create the DTO
        val nuevoUser = UsersDTO(
            role = Role.STUDENT,
            name = req.name,
            email = req.email,
            password_hash = if (req.password.isNotEmpty()) {
                PasswordManager.hash(req.password)
            } else {
                "" // For Firebase users without local password
            },
            created_at = LocalDateTime.now()
        )

        // 3. Insert and retrieve generated ID
        val generadoId = UsersDAO.insertar(nuevoUser)
        return nuevoUser.copy(id = generadoId)
    }

    /**
     * Login with email and password
     */
    fun login(req: LoginRequest): UsersDTO? {
        val user = UsersDAO.seleccionarPorEmail(req.email) ?: return null

        // If user has no password (comes from Firebase), can't do traditional login
        if (user.password_hash.isEmpty()) {
            println("⚠️ Firebase user attempting traditional login: ${user.email}")
            return null
        }

        return if (PasswordManager.verify(req.password, user.password_hash)) user else null
    }

    fun listarUsuarios(): List<UsersDTO> = UsersDAO.seleccionarTodos()

    fun buscarPorId(id: Long): UsersDTO? = UsersDAO.seleccionarPorId(id)

    fun buscarPorEmail(email: String): UsersDTO? = UsersDAO.seleccionarPorEmail(email)

    fun actualizarUsuario(email: String, req: UpdateUserRequest): Int {
        return UsersDAO.actualizarPerfil(email, req)
    }

    fun borrarUsuario(id: Long): Int = UsersDAO.eliminar(id)
}