package com.ProjV.services

import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.UsuariosDTO
import kotlin.collections.any

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object UsuariosService {

    /**
     * Obtiene todos los usuarios. Podría aplicar filtros o lógica adicional.
     */
    fun listarUsuarios(): List<UsuariosDTO> {
        return UsuariosDAO.seleccionarTodos()
    }

    /**
     * Busca un usuario por ID.
     */
    fun buscarPorId(id: Int): UsuariosDTO? {
        return UsuariosDAO.seleccionarPorId(id)
    }

    /**
     * Lógica para crear un usuario.
     * Aquí podríamos verificar si el email ya existe antes de insertar.
     */
    fun registrarUsuario(usuario: UsuariosDTO): Int {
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
    fun actualizarUsuario(id: Int, usuario: UsuariosDTO): Int {
        return UsuariosDAO.actualizar(id, usuario)
    }

    /**
     * Elimina un usuario.
     */
    fun borrarUsuario(id: Int): Int {
        return UsuariosDAO.eliminar(id)
    }
}