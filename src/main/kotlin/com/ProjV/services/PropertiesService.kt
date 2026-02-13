package com.ProjV.services

import com.ProjV.data.PropertyImagesDAO
import com.ProjV.data.PropertiesDAO
import com.ProjV.data.UsersDAO
import com.ProjV.data.TagsOfPropertyDAO // Asegúrate de que este DAO exista
import com.ProjV.domain.PropertyImageDTO
import com.ProjV.domain.PropertiesDTO
import com.ProjV.domain.UsersDTO
import java.time.LocalDateTime

object PropertiesService {

    /**
     * Valida si ya existe una propiedad en esas coordenadas antes de añadirla
     */
    fun addPropiedad(propiedad: PropertiesDTO): Long {
        val existe = PropertiesDAO.seleccionarPorLatitude(
            lat = propiedad.latitude ?: 0.0,
            lon = propiedad.longitude ?: 0.0
        ) != null

        if (existe) return -1
        return PropertiesDAO.insertarPropiedad(propiedad)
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
        return PropertiesDAO.seleccionarTodasPropiedades()
    }

    fun buscarPropiedadPorId(id: Long): PropertiesDTO? {
        return PropertiesDAO.seleccionarPorIdPropiedad(id)
    }

    /**
     * Verifica si el ID de la propiedad ya existe antes de registrar
     */
    fun registrarPropiedad(propiedad: PropertiesDTO): Long {
        val existe = PropertiesDAO.seleccionarPorIdPropiedad(propiedad.id) != null
        if (existe) return -1

        return PropertiesDAO.insertarPropiedad(propiedad)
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
        val properties = PropertiesDAO.seleccionarTodasPropiedades()
        return properties.map { property ->
            property.copy(tags = TagsOfPropertyDAO.getTagsByProperty(property.id))
        }
    }

    // --- MÉTODOS DE USUARIO (Se recomienda mover a UsuariosService) ---

    fun buscarPorEmail(email: String, pass: String): UsersDTO? {
        val usuario = UsersDAO.seleccionarPorEmail(email)
        return if (usuario != null && usuario.password_hash == pass) usuario else null
    }


}