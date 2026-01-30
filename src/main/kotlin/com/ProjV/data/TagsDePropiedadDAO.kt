package com.ProjV.data

import com.ProjV.domain.TagsDePropiedadDTO
import com.ProjV.domain.TagsDTO
import com.ProjV.domain.HogaresDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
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
        TagsDePropiedad.deleteWhere {
            (TagsDePropiedad.propertyId eq propertyId) and (TagsDePropiedad.tagId eq tagId)
        }
    }

    // Obtener todos los tags de una propiedad
    fun getTagsByProperty(propertyId: Long): List<TagsDTO> = transaction {
        (TagsDePropiedad innerJoin Tags)
            .selectAll().where { TagsDePropiedad.propertyId eq propertyId }
            .map {
                TagsDTO(
                    id = it[Tags.id],
                    name = it[Tags.nombreTag]
                )
            }
    }

    // Obtener todas las propiedades con un tag específico
    fun getPropertiesByTag(tagId: Long): List<Long> = transaction {
        TagsDePropiedad.selectAll().where { TagsDePropiedad.tagId eq tagId }
            .map { it[TagsDePropiedad.propertyId] }
    }

    // Reemplazar todos los tags de una propiedad
    fun setTagsDePropiedad(propertyId: Long, tagIds: List<Long>) = transaction {
        // Eliminar tags existentes
        TagsDePropiedad.deleteWhere { TagsDePropiedad.propertyId eq propertyId }

        // Añadir nuevos tags
        tagIds.forEach { tagId ->
            TagsDePropiedad.insert {
                it[TagsDePropiedad.propertyId] = propertyId
                it[TagsDePropiedad.tagId] = tagId
            }
        }
    }
}