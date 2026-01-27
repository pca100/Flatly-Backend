package com.ProjV.data

import com.ProjV.domain.UsuariosDTO
import com.ProjV.security.PasswordManager
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object UsuariosDAO {
    private fun ResultRow.tousersDTO() = UsuariosDTO(
        id = this[Usuarios.id],
        role = this[Usuarios.role],
        name = this[Usuarios.nombre],
        email = this[Usuarios.email],
        password_hash = this[Usuarios.password],
        created_at = this[Usuarios.createdUserAt],
    )

    fun insertar(u: UsuariosDTO) = transaction {
        Usuarios.insert {
            it[nombre] = u.name
            it[email] = u.email
            it[password] = PasswordManager.hash(u.password_hash)
            it[createdUserAt] = u.created_at
        } get Usuarios.id
    }

    fun actualizar(id: Long, u: UsuariosDTO) = transaction {
        Usuarios.update({ Usuarios.id eq id }) {
            it[nombre] = u.name
            it[email] = u.email
            it[password] = PasswordManager.hash(u.password_hash)
            it[createdUserAt] = u.created_at
        }
    }

    fun seleccionarTodos() = transaction {
        Usuarios.selectAll().map { it.tousersDTO() }
    }

    fun seleccionarPorId(id: Long) = transaction {
        Usuarios.selectAll().where { Usuarios.id eq id }
            .map { it.tousersDTO() }
            .singleOrNull()
    }

    fun seleccionarPorEmail(email: String): UsuariosDTO? = transaction {
        Usuarios.select { Usuarios.email eq email }
            .map { it.tousersDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Long) = transaction {
        Usuarios.deleteWhere { Usuarios.id eq id }
    }
}