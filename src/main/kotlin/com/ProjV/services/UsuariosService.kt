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

    fun register(req: RegisterRequest): UsuariosDTO? {
        // 1. Verificamos si ya existe
        if (UsuariosDAO.seleccionarPorEmail(req.email) != null) return null

        // 2. Creamos el DTO (El ID es nulo porque lo genera la DB)
        val nuevoUser = UsuariosDTO(
            role = Role.STUDENT,
            name = req.name,
            email = req.email,
            password_hash = PasswordManager.hash(req.password),
            created_at = LocalDateTime.now(),
            googleid = null
        )

        // 3. Insertamos y recuperamos el ID generado
        val generadoId = UsuariosDAO.insertar(nuevoUser)
        return nuevoUser.copy(id = generadoId)
    }

    /**
     * Registra un usuario que viene de Google OAuth
     * No necesita contraseña porque se autentica con Google
     */
    fun registrarUsuarioGoogle(usuario: UsuariosDTO): Long {
        // Verificar si ya existe
        if (UsuariosDAO.seleccionarPorEmail(usuario.email) != null) return -1

        return UsuariosDAO.insertar(usuario)
    }

    fun login(req: LoginRequest): UsuariosDTO? {
        val user = UsuariosDAO.seleccionarPorEmail(req.email) ?: return null

        // Si el usuario tiene googleId y no password, no puede hacer login normal
        if (user.googleid != null && user.password_hash.isEmpty()) {
            println("⚠️ Usuario de Google intentando login normal: ${user.email}")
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