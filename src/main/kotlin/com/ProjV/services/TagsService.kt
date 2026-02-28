package com.ProjV.services

import com.ProjV.data.PropertyTagsDAO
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
        return TagsDAO.getAllTags()
    }

    /**
     * Busca un tag por ID.
     */
    fun buscarPorIdTag(id: Long): TagsDTO? {
        return TagsDAO.getTagById(id)
    }

    /**
     * Lógica para crear un tag.
     * Aquí podríamos verificar si la id ya existe antes de insertar.
     */
    fun registrarTag(tag: TagsDTO): Long {
        // Validar por nombre ya que el id siempre llega como 0
        val existe = TagsDAO.getAllTags().any { it.name.equals(tag.name, ignoreCase = true) }
        if (existe) return -1
        return TagsDAO.insertTag(tag)
    }

    /**
     * Actualiza un tag existente.
     */
    fun actualizarTag(id: Long, tag: TagsDTO): Int {
        return TagsDAO.updateTag(id, tag)
    }

    /**
     * Elimina un tag.
     */
    fun borrartag(id: Long): Int {
        return TagsDAO.deleteTag(id)
    }
    fun getTagsByProperty(propertyId: Long): List<TagsDTO> {
        return PropertyTagsDAO.getTagsByProperty(propertyId)
    }
}