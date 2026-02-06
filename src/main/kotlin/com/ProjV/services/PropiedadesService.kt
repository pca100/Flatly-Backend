package com.ProjV.services

import com.ProjV.data.ImagenesPropiedadDAO
import com.ProjV.data.PropiedadesDAO
import com.ProjV.data.UsuariosDAO
import com.ProjV.data.TagsDePropiedadDAO // Asegúrate de que este DAO exista
import com.ProjV.domain.PropertyImageDTO
import com.ProjV.domain.PropiedadesDTO
import com.ProjV.domain.UsuariosDTO
import java.time.LocalDateTime
import java.math.BigDecimal

object PropiedadesService {

    /**
     * Valida si ya existe una propiedad en esas coordenadas antes de añadirla
     */
    fun addPropiedad(propiedad: PropiedadesDTO): Long {
        val existe = PropiedadesDAO.seleccionarPorLatitude(
            lat = propiedad.latitude ?: 0.0,
            lon = propiedad.longitude ?: 0.0
        ) != null

        if (existe) return -1
        return PropiedadesDAO.insertarPropiedad(propiedad)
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
        return ImagenesPropiedadDAO.addImage(image)
    }

    fun listarPropiedades(): List<PropiedadesDTO> {
        return PropiedadesDAO.seleccionarTodasPropiedades()
    }

    fun buscarPropiedadPorId(id: Long): PropiedadesDTO? {
        return PropiedadesDAO.seleccionarPorIdPropiedad(id)
    }

    /**
     * Verifica si el ID de la propiedad ya existe antes de registrar
     */
    fun registrarPropiedad(propiedad: PropiedadesDTO): Long {
        val existe = PropiedadesDAO.seleccionarPorIdPropiedad(propiedad.id) != null
        if (existe) return -1

        return PropiedadesDAO.insertarPropiedad(propiedad)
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

    fun getPropertiesWithTags(): List<PropiedadesDTO> {
        val properties = PropiedadesDAO.seleccionarTodasPropiedades()
        return properties.map { property ->
            property.copy(tags = TagsDePropiedadDAO.getTagsByProperty(property.id))
        }
    }

    // --- MÉTODOS DE USUARIO (Se recomienda mover a UsuariosService) ---

    fun buscarPorEmail(email: String, pass: String): UsuariosDTO? {
        val usuario = UsuariosDAO.seleccionarPorEmail(email)
        return if (usuario != null && usuario.password_hash == pass) usuario else null
    }


}