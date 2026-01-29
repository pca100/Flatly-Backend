package com.ProjV.data

import com.ProjV.domain.MiembrosHogarDTO
import com.ProjV.domain.UsuariosDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object MiembrosHogarDAO {

    // Añadir miembro a un hogar
    fun addMember(householdId: Long, userId: Long) = transaction {
        HouseholdMembers.insert {
            it[HouseholdMembers.householdId] = householdId
            it[HouseholdMembers.userId] = userId
        }
    }

    // Eliminar miembro de un hogar
    fun removeMember(householdId: Long, userId: Long) = transaction {
        HouseholdMembers.deleteWhere {
            (HouseholdMembers.householdId eq householdId) and
                    (HouseholdMembers.userId eq userId)
        }
    }

    // Obtener todos los miembros de un hogar
    fun getMembersByHousehold(householdId: Long): List<UsuariosDTO> = transaction {
        (HouseholdMembers innerJoin Usuarios)
            .select { HouseholdMembers.householdId eq householdId }
            .map { UsuariosDAO.resultRowToDTO(it) }
    }

    // Obtener todos los hogares de un usuario
    fun getHouseholdsByUser(userId: Long): List<Long> = transaction {
        HouseholdMembers.select { HouseholdMembers.userId eq userId }
            .map { it[HouseholdMembers.householdId] }
    }

    // Verificar si un usuario es miembro de un hogar
    fun isMember(householdId: Long, userId: Long): Boolean = transaction {
        HouseholdMembers.select {
            (HouseholdMembers.householdId eq householdId) and
                    (HouseholdMembers.userId eq userId)
        }.count() > 0
    }
}