package com.ProjV.services

import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.UsuariosDTO
import com.ProjV.domain.request.LoginRequest
import com.ProjV.domain.request.RegisterRequest
import com.ProjV.domain.request.ActualizarUsuarioRequest
import com.ProjV.security.PasswordManager
import com.ProjV.data.Role
import java.time.LocalDateTime

object UsuariosService {

    /**
     * Register a new user
     */
    fun register(req: RegisterRequest): UsuariosDTO? {
        // 1. Check if already exists
        if (UsuariosDAO.seleccionarPorEmail(req.email) != null) return null

        // 2. Create the DTO
        val nuevoUser = UsuariosDTO(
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
        val generadoId = UsuariosDAO.insertar(nuevoUser)
        return nuevoUser.copy(id = generadoId)
    }

    /**
     * Login with email and password
     */
    fun login(req: LoginRequest): UsuariosDTO? {
        val user = UsuariosDAO.seleccionarPorEmail(req.email) ?: return null

        // If user has no password (comes from Firebase), can't do traditional login
        if (user.password_hash.isEmpty()) {
            println("⚠️ Firebase user attempting traditional login: ${user.email}")
            return null
        }

        return if (PasswordManager.verify(req.password, user.password_hash)) user else null
    }

    fun listarUsuarios(): List<UsuariosDTO> = UsuariosDAO.seleccionarTodos()

    fun buscarPorId(id: Long): UsuariosDTO? = UsuariosDAO.seleccionarPorId(id)

    fun buscarPorEmail(email: String): UsuariosDTO? = UsuariosDAO.seleccionarPorEmail(email)

    fun actualizarUsuario(email: String, req: ActualizarUsuarioRequest): Int {
        return UsuariosDAO.actualizarPerfil(email, req)
    }

    fun borrarUsuario(id: Long): Int = UsuariosDAO.eliminar(id)
}