package com.ProjV.services

import com.ProjV.data.TagsDAO
import com.ProjV.domain.TagsDTO
import kotlin.collections.any

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object TagsService {

    /**
     * Obtiene todos los Tags. Podría aplicar filtros o lógica adicional.
     */
    fun listarTags(): List<TagsDTO> {
        return TagsDAO.seleccionarTodasTags()
    }

    /**
     * Busca un tag por ID.
     */
    fun buscarPorIdTag(id: Long): TagsDTO? {
        return TagsDAO.seleccionarPorIdTag(id)
    }

    /**
     * Lógica para crear un tag.
     * Aquí podríamos verificar si la id ya existe antes de insertar.
     */
    fun registrarTag(tag: TagsDTO): Long {
        // Ejemplo de regla de negocio: Comprobar si la id ya está en la lista
        val existe = TagsDAO.seleccionarTodasTags().any { it.id == tag.id }
        if (existe) return -1

        return TagsDAO.insertarTag(tag)
    }

    /**
     * Actualiza un tag existente.
     */
    fun actualizarTag(id: Long, tag: TagsDTO): Int {
        return TagsDAO.actualizarTag(id, tag)
    }

    /**
     * Elimina un tag.
     */
    fun borrartag(id: Long): Int {
        return TagsDAO.eliminar(id)
    }
}