package com.ProjV.data

import com.ProjV.domain.HouseholdsDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object HouseholdDAO {
    private fun ResultRow.toHogaresDTO() = HouseholdsDTO(
        id = this[Hogares.id],
        name = this[Hogares.name],
        createdBy = this[Hogares.createdBy],
        property_id = this[Hogares.property_id],
        householdsCreatedAt = this[Hogares.householdsCreatedAt],

    )
    fun insertarHogar(h: HouseholdsDTO) = transaction {
        Hogares.insert {
            it[name] = h.name
            it[createdBy] = h.createdBy
        }get Hogares.id
    }
    fun actualizarHogares(h: HouseholdsDTO) = transaction {
        Hogares.update({ Hogares.id eq h.id }) {
            it[name] = h.name
            it[createdBy] = h.createdBy
        }
    }
    fun seleccionarTodosHogares() = transaction {
        Hogares.selectAll().map { it.toHogaresDTO() }
    }
    fun seleccionarHogarPorId (id: Long) = transaction {
        Hogares.selectAll().where { Hogares.id eq id }
            .map { it.toHogaresDTO() }
            .singleOrNull()
    }

    fun eliminarHogar(householdId: Long): Boolean {
        return try {
            transaction {
                // Eliminamos el hogar que coincida con el ID
                val filasEliminadas = Hogares.deleteWhere { Hogares.id eq householdId }

                // Retorna true si se eliminó algo (el hogar existía)
                filasEliminadas > 0
            }
        } catch (e: Exception) {
            println("Error al eliminar el hogar: ${e.message}")
            false
        }
    }
}