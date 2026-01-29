package com.ProjV.data

import com.ProjV.domain.PropertyTagDTO
import com.ProjV.domain.TagsDePropiedadDTO
import com.ProjV.domain.TagsDTO
import com.ProjV.domain.HogaresDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.text.set

object TagsDePropiedadDAO {
    private fun ResultRow.toTagsDePropiedadDTO() = TagsDePropiedadDTO(
        propertyId = this[TagsDePropiedad.propertyId],
        tagId = this[TagsDePropiedad.tagId],
    )

    // Añadir un tag a una propiedad
    fun addTagDepropiedad(propertyId: Long, tagId: Long) =transaction {
        TagsDePropiedad.insert {
            it[TagsDePropiedad.propertyId] = propertyId
            it[TagsDePropiedad.tagId] = tagId
        }
    }






    // Eliminar un tag de una propiedad
    fun removeTagFromProperty(propertyId: Long, tagId: Long) = transaction {
        PropertyTags.deleteWhere {
            (PropertyTags.propertyId eq propertyId) and (PropertyTags.tagId eq tagId)
        }
    }

    // Obtener todos los tags de una propiedad
    fun getTagsByProperty(propertyId: Long): List<TagsDTO> = transaction {
        (PropertyTags innerJoin Tags)
            .select { PropertyTags.propertyId eq propertyId }
            .map {
                TagsDTO(
                    id = it[Tags.id],
                    name = it[Tags.nombreTag]
                )
            }
    }

    // Obtener todas las propiedades con un tag específico
    fun getPropertiesByTag(tagId: Long): List<Long> = transaction {
        PropertyTags.select { PropertyTags.tagId eq tagId }
            .map { it[PropertyTags.propertyId] }
    }

    // Reemplazar todos los tags de una propiedad
    fun setPropertyTags(propertyId: Long, tagIds: List<Long>) = transaction {
        // Eliminar tags existentes
        PropertyTags.deleteWhere { PropertyTags.propertyId eq propertyId }

        // Añadir nuevos tags
        tagIds.forEach { tagId ->
            PropertyTags.insert {
                it[PropertyTags.propertyId] = propertyId
                it[PropertyTags.tagId] = tagId
            }
        }
    }
}