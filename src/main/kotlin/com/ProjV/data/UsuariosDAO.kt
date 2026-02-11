package com.ProjV.data

import com.ProjV.domain.UsuariosDTO
import com.ProjV.domain.request.ActualizarUsuarioRequest
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object UsuariosDAO {

    fun ResultRow.toUsuariosDTO() = UsuariosDTO(
        id = this[Usuarios.id],
        role = this[Usuarios.role],
        name = this[Usuarios.nombre],
        email = this[Usuarios.email],
        password_hash = this[Usuarios.password],
        created_at = this[Usuarios.createdUserAt],
        phone = this[Usuarios.phone],
        avatarUrl = this[Usuarios.avatarUrl]
    )

    fun insertar(u: UsuariosDTO): Long = transaction {
        Usuarios.insert {
            it[nombre] = u.name
            it[email] = u.email
            it[password] = u.password_hash
            it[role] = u.role
            it[createdUserAt] = u.created_at
            it[phone] = u.phone
            it[avatarUrl] = u.avatarUrl
        } get Usuarios.id
    }

    fun seleccionarTodos(): List<UsuariosDTO> = transaction {
        Usuarios.selectAll().map { it.toUsuariosDTO() }
    }

    fun seleccionarPorId(id: Long): UsuariosDTO? = transaction {
        Usuarios.selectAll().where { Usuarios.id eq id }
            .map { it.toUsuariosDTO() }
            .singleOrNull()
    }

    fun seleccionarPorEmail(email: String): UsuariosDTO? = transaction {
        Usuarios.selectAll().where { Usuarios.email eq email }
            .map { it.toUsuariosDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Long): Int = transaction {
        Usuarios.deleteWhere { Usuarios.id eq id }
    }

    fun actualizarPerfil(email: String, req: ActualizarUsuarioRequest): Int = transaction {
        Usuarios.update({ Usuarios.email eq email }) {
            it[nombre] = req.name
            it[phone] = req.phone
            it[avatarUrl] = req.avatarUrl
        }
    }

    fun actualizarRol(userId: Long, newRole: Role): Boolean {
        return try {
            transaction {
                val filasActualizadas = Usuarios.update({ Usuarios.id eq userId }) {
                    it[role] = newRole
                }
                filasActualizadas > 0 // Retorna true si encontró al usuario y lo cambió
            }
        } catch (e: Exception) {
            println("Error al actualizar: ${e.message}")
            false
        }
    }

}