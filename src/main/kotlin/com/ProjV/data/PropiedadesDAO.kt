package com.ProjV.data

import com.ProjV.domain.PropiedadesDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import kotlin.Int

object PropiedadesDAO {
    private fun ResultRow.toPropiedadesDTO() = PropiedadesDTO(
        id = this[Propiedades.id],
        ownerId = this[Propiedades.ownerId],
        title = this[Propiedades.title],
        description = this[Propiedades.description],
        priceMonth = this[Propiedades.priceMonth],
        city = this[Propiedades.city],
        zone = this[Propiedades.zone],
        rooms = this[Propiedades.rooms].toInt(),
        expensesIncluded = this[Propiedades.expensesIncluded],
        propertiesCreatedAt = this[Propiedades.propiertiesCreatedAt].format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME),
    )

    fun insertarPropiedad(p: PropiedadesDTO) = transaction {
        Propiedades.insert {
            it[ownerId] = p.ownerId
            it[title] = p.title
            it[description] = p.description
            it[priceMonth] = p.priceMonth
            it[city] = p.city
            it[zone] = p.zone
            it[rooms] = p.rooms
            it[expensesIncluded] = p.expensesIncluded
        }
    }

    fun actualizar(id: Long, p: PropiedadesDTO) = transaction {
        Propiedades.update({ Propiedades.id eq id }) {
            it[ownerId] = p.ownerId
            it[title] = p.title
            it[description] = p.description
            it[priceMonth] = p.priceMonth
            it[city] = p.city
            it[zone] = p.zone
            it[rooms] = p.rooms
            it[expensesIncluded] = p.expensesIncluded
        }
    }

    fun seleccionarTodasPropiedades() = transaction {
        Propiedades.selectAll().map { it.toPropiedadesDTO() }
    }

    fun seleccionarPorIdPropiedad(id: Long) = transaction {
        Propiedades.selectAll().where { Propiedades.id eq id }
            .map { it.toPropiedadesDTO() }
            .singleOrNull()
    }

    fun seleccionarPorOwnerId(idOwner: Long): List<PropiedadesDTO> = transaction {
        Propiedades.selectAll().where { Propiedades.ownerId eq idOwner }
            .map { it.toPropiedadesDTO() }
    }

    fun eliminarPropiedad(id: Long) = transaction {
        Propiedades.deleteWhere { Propiedades.id eq id }
    }
}