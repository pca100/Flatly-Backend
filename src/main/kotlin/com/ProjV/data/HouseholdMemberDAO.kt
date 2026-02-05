package com.ProjV.data

import com.ProjV.domain.UsuariosDTO
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

object HouseholdMemberDAO {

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
        // Importante: Asegúrate de importar la función de extensión si el IDE te lo pide
        (HouseholdMembers innerJoin Usuarios)
            .selectAll().where { HouseholdMembers.householdId eq householdId }
            .map { 
                // Usamos el objeto UsuariosDAO para acceder a la extensión
                with(UsuariosDAO) { it.toUsuariosDTO() } 
            }
    }



    // Obtener todos los hogares de un usuario
    fun getHouseholdsByUser(userId: Long): List<Long> = transaction {
        HouseholdMembers.selectAll().where { HouseholdMembers.userId eq userId }
            .map { it[HouseholdMembers.householdId] }
    }

    // Verificar si un usuario es miembro de un hogar
    fun isMember(householdId: Long, userId: Long): Boolean = transaction {
        HouseholdMembers.selectAll().where {
            (HouseholdMembers.householdId eq householdId) and
                    (HouseholdMembers.userId eq userId)
        }.count() > 0
    }
}