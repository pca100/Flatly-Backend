package com.ProjV.services

import com.ProjV.data.ImagenesPropiedadDAO
import com.ProjV.data.PropiedadesDAO
import com.ProjV.data.UsuariosDAO
import com.ProjV.domain.PropertyImageDTO
import com.ProjV.domain.PropiedadesDTO
import com.ProjV.domain.UsuariosDTO
import io.ktor.util.date.Month
import org.jetbrains.exposed.dao.id.EntityID
import java.time.LocalDateTime
import javax.print.attribute.standard.Destination
import kotlin.collections.any

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object PropiedadesService {
/*
    fun addPropiedad(propiedad: PropiedadesDTO) {
        val existe = PropiedadesDAO.seleccionarPorLatitude(lat = propiedad.latitude. , lon = propiedad.longitude) != null


    }

 */
        /*
        ownerId: Long,
        title: String,
        destination: String,
        priceMonth: Month,
        city: String?,
        rooms: Int?,
        latitude: Double,
        longitude: Double,
        address: String?,
        bathrooms: Int?,
        squareMeters: Int?,
        isFurnished: Boolean,
        ): PropiedadesDTO {

    }

         */
/*
    fun addImage(propertyId: Long, url: String, isMain: Boolean = false): Long {
        val image = PropertyImageDTO(
            id = 0,
            propertyId = propertyId,
            url = url,
            orderIndex = 0,
            isMain = isMain,
            createdAt = LocalDateTime.now()


        )
        return ImagenesPropiedadDAO.addImage(image)  // ✅ Nombre correcto
    }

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

    fun addTagToProperty(propertyId: Long, tagId: Long) {
        PropertyTagsDAO.addTagToProperty(propertyId, tagId)
    }

    fun setPropertyTags(propertyId: Long, tagIds: List<Long>) {
        PropertyTagsDAO.setPropertyTags(propertyId, tagIds)
    }

    fun getPropertiesWithTags(): List<PropiedadesDTO> {
        val properties = PropiedadesDAO.seleccionarTodasPropiedades()
        return properties.map { property ->
            property.copy(tags = PropertyTagsDAO.getTagsByProperty(property.id))
        }
    }

    fun buscarPropiedades(
        city: String?,
        minPrice: Double?,
        maxPrice: Double?,
        rooms: Int?,
        tagIds: List<Long>?
    ): List<PropiedadesDTO> {
        // Implementar lógica de filtrado
        // Puedes hacer esto con SQL nativo o Exposed DSL
    }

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

 */
}