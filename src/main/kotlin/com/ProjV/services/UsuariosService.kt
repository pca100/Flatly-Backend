package com.ProjV.services

import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.LoginRequest
import com.ProjV.domain.UsuariosDTO
import kotlin.collections.any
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
     * Lógica para crear un usuario.
     * Aquí podríamos verificar si el email ya existe antes de insertar.
     */
    fun registrarUsuario(usuario: UsuariosDTO): Long {
        // Ejemplo de regla de negocio: Comprobar si el email ya está en la lista
        val existe = UsuariosDAO.seleccionarTodos().any { it.email == usuario.email }
        if (existe) return -1

        return UsuariosDAO.insertar(usuario)
    }

    /**
     * Valida las credenciales de un usuario.
     */
    fun buscarPorEmail(email: String, pass: String): UsuariosDTO? {
        val usuario = UsuariosDAO.seleccionarPorEmail(email)
        // Comparamos el email y la contraseña antes de dar el OK
        return if (usuario != null && usuario.password_hash == pass) usuario else null
    }

    /**
     * Actualiza un usuario existente.
     */
    fun actualizarUsuario(id: Long, usuario: UsuariosDTO): Int {
        return UsuariosDAO.actualizar(id, usuario)
    }

    /**
     * Elimina un usuario.
     */
    fun borrarUsuario(id: Long): Int {
        return UsuariosDAO.eliminar(id)
    }
}