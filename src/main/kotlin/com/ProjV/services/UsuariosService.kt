package com.ProjV.services

import com.ProjV.com.ProjV.domain.request.RegisterRequest
import com.ProjV.data.Role
import com.ProjV.data.Usuarios
import com.ProjV.data.Usuarios.password
import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.request.LoginRequest
import com.ProjV.domain.UsuariosDTO
import com.ProjV.domain.request.ActualizarUsuarioRequest
import com.ProjV.security.PasswordManager


/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object UsuariosService {

    //inicio de sesion
    fun login(loginReq: LoginRequest): UsuariosDTO? {
        // 1. Buscamos al usuario solo por email usando el DAO
        val usuario = UsuariosDAO.seleccionarPorEmail(loginReq.email)
            ?: return null // Si no existe el mail, fuera

        // 2. Usamos el PasswordManager para comparar la pass plana con el hash de la DB
        val esValida = PasswordManager.verify(loginReq.password, usuario.password_hash)

        return if (esValida) usuario else null
    }
    /**
     * Obtiene todos los usuarios. Podría aplicar filtros o lógica adicional.
     */
    fun listarUsuarios(): List<UsuariosDTO> {
        return UsuariosDAO.seleccionarTodos()
    }

    /**
     * Busca un usuario por ID.
     */
    fun buscarPorId(id: Long): UsuariosDTO? {
        return UsuariosDAO.seleccionarPorId(id)
    }


    /**
     * Logic to create user
     * verifi duplicates and transform the Request to DTO for DAO
     */
    fun register(registerReq: RegisterRequest): UsuariosDTO? {

        /**
         * verifi the email exist
         */
        val usuarioExistente = UsuariosDAO.seleccionarPorEmail(registerReq.email)

        /**
         * check the user exist
         */
        if (usuarioExistente != null) return null

        /**
         * Maped the RegisterRequest to UsuariosDTO
         */
        val nuevoUsuarioDTO = UsuariosDTO(
            id = 0L, // Valor temporal, la DB lo ignorará en el insert
            role = Role.STUDENT, // O el rol por defecto que prefieras
            name = registerReq.name,
            email = registerReq.email,
            password_hash = registerReq.password,
            created_at = java.time.LocalDateTime.now()
        )

        // 3. Insertamos. UsuariosDAO.insertar devuelve un Long directamente.
        val idGenerado: Long = UsuariosDAO.insertar(nuevoUsuarioDTO)

        // 4. Retornamos el DTO con su ID real generado por la base de datos
        return nuevoUsuarioDTO.copy(id = idGenerado)
    }

    /**
     * Actualiza un usuario existente.
     */
    fun actualizarUsuario(email: String, req: ActualizarUsuarioRequest): Int {
        return UsuariosDAO.actualizarPerfil(email , req)
    }


    /**
     * Elimina un usuario.
     */
    fun borrarUsuario(id: Long): Int {
        return UsuariosDAO.eliminar(id)
    }
}