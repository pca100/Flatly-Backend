package com.ProjV.services

import com.ProjV.data.PropiedadesDAO
import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.PropiedadesDTO
import com.ProjV.domain.UsuariosDTO
import kotlin.collections.any

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object PropiedadesService {

    /**
     * Obtiene todos los Propiedades. Podría aplicar filtros o lógica adicional.
     */
    fun listarPropiedades(): List<PropiedadesDTO> {
        return PropiedadesDAO.seleccionarTodasPropiedades()
    }

    /**
     * Busca un Propiedades por ID.
     */
    fun buscarPropiedadPorId(id: Long): PropiedadesDTO? {
        return PropiedadesDAO.seleccionarPorIdPropiedad(id)
    }

    /**
     * Lógica para crear un propiedad.
     * Aquí podríamos verificar si el alguien ya ha registrado ese piso antes.
     */
    /*
    //recordatorio necesitamos aplicar la conexion con la verificacion de vivienda
    fun registrarPropiedad(propiedad: PropiedadesDTO): Long {
        // Ejemplo de regla de negocio: Comprobar si el id ya está en la lista
        val existe = UsuariosDAO.seleccionarTodos().any { it.id == propiedad.id }
        if (existe) return -1

        return PropiedadesDAO.insertarPropiedad(propiedad)
    }

     */

    /**
     * Valida las credenciales de un prpiedad.
     */
    /*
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

     */
}