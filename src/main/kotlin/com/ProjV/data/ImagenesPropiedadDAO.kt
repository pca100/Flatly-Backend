package com.ProjV.data

import com.ProjV.domain.PropertyImageDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object ImagenesPropiedadDAO {

    private fun ResultRow.toPropertyImageDTO() = PropertyImageDTO(
        id = this[PropertyImages.id],
        propertyId = this[PropertyImages.propertyId],
        url = this[PropertyImages.url],
        orderIndex = this[PropertyImages.orderIndex],
        isMain = this[PropertyImages.isMain],
        createdAt = this[PropertyImages.createdAt]
    )

    // Añadir imagen
    fun addImage(image: PropertyImageDTO): Long = transaction {
        PropertyImages.insert {
            it[propertyId] = image.propertyId
            it[url] = image.url
            it[orderIndex] = image.orderIndex
            it[isMain] = image.isMain
        } get PropertyImages.id
    }

    // Obtener imágenes de una propiedad
    fun getImagesByProperty(propertyId: Long): List<PropertyImageDTO> = transaction {
        PropertyImages.select { PropertyImages.propertyId eq propertyId }
            .orderBy(PropertyImages.orderIndex to SortOrder.ASC)
            .map { it.toPropertyImageDTO() }
    }

    // Obtener imagen principal
    fun getMainImage(propertyId: Long): PropertyImageDTO? = transaction {
        PropertyImages.select {
            (PropertyImages.propertyId eq propertyId) and
                    (PropertyImages.isMain eq true)
        }
            .map { it.toPropertyImageDTO() }
            .singleOrNull()
    }

    // Establecer imagen principal
    fun setMainImage(propertyId: Long, imageId: Long) = transaction {
        // Quitar isMain de todas las imágenes de la propiedad
        PropertyImages.update({ PropertyImages.propertyId eq propertyId }) {
            it[isMain] = false
        }

        // Establecer la nueva imagen principal
        PropertyImages.update({ PropertyImages.id eq imageId }) {
            it[isMain] = true
        }
    }

    // Eliminar imagen
    fun deleteImage(imageId: Long) = transaction {
        PropertyImages.deleteWhere { PropertyImages.id eq imageId }
    }

    // Eliminar todas las imágenes de una propiedad
    fun deleteImagesByProperty(propertyId: Long) = transaction {
        PropertyImages.deleteWhere { PropertyImages.propertyId eq propertyId }
    }
}