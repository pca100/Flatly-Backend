package com.ProjV.data

import com.ProjV.domain.UsersDTO
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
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

    fun getMembersByHousehold(householdId: Long): List<UsersDTO> = transaction {
        (HouseholdMembers innerJoin Users)
            .selectAll().where { HouseholdMembers.householdId eq householdId }
            .map { row ->
                UsersDTO(
                    // 1. Usamos .value porque Users.id es una columna de ID (EntityID)
                    id = row[Users.id],
                    email = row[Users.email],
                    name = row[Users.name],
                    role = row[Users.role],

                    // 2. No puedes pasar "", debes pasar el valor de la base de datos
                    // row[Users.created_at] ya devuelve un LocalDateTime, así que encajará perfecto
                    password_hash = "",
                    created_at = row[Users.createdAt] // Revisa si se llama createdAt o created_at en tu tabla
                )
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