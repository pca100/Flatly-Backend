package com.ProjV.services

import com.ProjV.data.PropertyImagesDAO
import com.ProjV.data.PropertiesDAO
import com.ProjV.data.UsersDAO
import com.ProjV.data.PropertyTagsDAO // Asegúrate de que este DAO exista
import com.ProjV.domain.PropertyImageDTO
import com.ProjV.domain.PropertiesDTO
import com.ProjV.domain.UsersDTO
import java.time.LocalDateTime

object PropertiesService {

    /**
     * Valida si ya existe una propiedad en esas coordenadas antes de añadirla
     */
    fun addPropiedad(propiedad: PropertiesDTO): Long {
        val existe = PropertiesDAO.getPropertyByCoordinates(
            lat = propiedad.latitude ?: 0.0,
            lon = propiedad.longitude ?: 0.0
        ) != null

        if (existe) return -1
        return PropertiesDAO.insertProperty(propiedad)
    }

    /**
     * Añade una imagen a una propiedad
     */
    fun addImage(propertyId: Long, url: String, isMain: Boolean = false): Long {
        val image = PropertyImageDTO(
            id = 0,
            propertyId = propertyId,
            url = url,
            orderIndex = 0,
            isMain = isMain,
            createdAt = LocalDateTime.now()
        )
        return PropertyImagesDAO.addImage(image)
    }

    fun listarPropiedades(): List<PropertiesDTO> {
        return PropertiesDAO.getAllProperties()
    }

    fun buscarPropiedadPorId(id: Long): PropertiesDTO? {
        return PropertiesDAO.getPropertyById(id)
    }

    /**
     * Verifica si el ID de la propiedad ya existe antes de registrar
     */
    fun registrarPropiedad(propiedad: PropertiesDTO): Long {
        val existe = PropertiesDAO.getPropertyById(propiedad.id) != null
        if (existe) return -1

        return PropertiesDAO.insertProperty(propiedad)
    }

    fun listarPropiedadesCompletas(): List<PropertiesDTO> {
        val properties = PropertiesDAO.getAllProperties()
        return properties.map { property ->
            property.copy(
                tags = PropertyTagsDAO.getTagsByProperty(property.id),
                images = PropertyImagesDAO.getImagesByProperty(property.id)
            )
        }
    }

    fun buscarPropiedadCompletaPorId(id: Long): PropertiesDTO? {
        val property = PropertiesDAO.getPropertyById(id) ?: return null
        return property.copy(
            tags = PropertyTagsDAO.getTagsByProperty(property.id),
            images = PropertyImagesDAO.getImagesByProperty(property.id)
        )
    }

    // --- MÉTODOS DE BÚSQUEDA Y FILTRADO ---

    /*fun buscarPropiedades(
        city: String?,
        minPrice: Double?,
        maxPrice: Double?,
        rooms: Int?,
        tagIds: List<Long>?
    ): List<PropiedadesDTO> {
        // Aquí deberías llamar a una función en PropiedadesDAO que maneje estos filtros
        return PropiedadesDAO.buscarConFiltros(city, minPrice, maxPrice, rooms, tagIds)
    }

     */

    // --- GESTIÓN DE TAGS ---

    fun getPropertiesWithTags(): List<PropertiesDTO> {
        val properties = PropertiesDAO.getAllProperties()
        return properties.map { property ->
            property.copy(tags = PropertyTagsDAO.getTagsByProperty(property.id))
        }
    }

    // --- MÉTODOS DE USUARIO (Se recomienda mover a UsuariosService) ---

    fun buscarPorEmail(email: String, pass: String): UsersDTO? {
        val usuario = UsersDAO.getUserByEmail(email)
        return if (usuario != null && usuario.password_hash == pass) usuario else null
    }

    fun addPropiedadCompleta(
        propiedad: PropertiesDTO,
        tagIds: List<Long> = emptyList(),
        imageUrls: List<String> = emptyList()
    ): Long {
        val existe = PropertiesDAO.getPropertyByCoordinates(
            lat = propiedad.latitude ?: 0.0,
            lon = propiedad.longitude ?: 0.0
        ) != null
        if (existe) return -1

        val propertyId = PropertiesDAO.insertProperty(propiedad)

        // Insertar tags
        tagIds.forEach { tagId ->
            runCatching { PropertyTagsDAO.addTagToProperty(propertyId, tagId) }
        }

        // Insertar imágenes
        imageUrls.forEachIndexed { index, url ->
            val image = PropertyImageDTO(
                id = 0,
                propertyId = propertyId,
                url = url,
                orderIndex = index,
                isMain = index == 0,  // la primera imagen es la principal
                createdAt = LocalDateTime.now()
            )
            PropertyImagesDAO.addImage(image)
        }

        return propertyId
    }


}