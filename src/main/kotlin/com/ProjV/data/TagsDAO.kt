package com.ProjV.data

import com.ProjV.domain.TagsDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update


object TagsDAO {
    private fun ResultRow.toTagsDTO() = TagsDTO(
        id = this[Tags.id],
        name = this[Tags.nombreTag],
    )

    fun insertarTag(t: TagsDTO) = transaction {
        Tags.insert {
            it[nombreTag] = t.name
        } get Tags.id
    }
    
    fun actualizarTag(id: Long, t: TagsDTO) = transaction {
        Tags.update({ Tags.id eq id }) {
            it[nombreTag] = t.name
        }
    }

    fun seleccionarTodasTags() = transaction {
        Tags.selectAll().map { it.toTagsDTO() }
    }

    fun seleccionarPorIdTag(id: Long) = transaction {
        Tags.selectAll().where { Tags.id eq id }
            .map { it.toTagsDTO() }
            .singleOrNull()
    }
    

    fun eliminar(id: Long) = transaction {
        Tags.deleteWhere { Tags.id eq id }
    }
}