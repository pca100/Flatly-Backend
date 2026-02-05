package com.ProjV.data

import com.ProjV.domain.UsuariosDTO
import com.ProjV.domain.request.ActualizarUsuarioRequest
import com.ProjV.security.PasswordManager
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object UsuariosDAO {
    private fun ResultRow.toUsuariosDTO() = UsuariosDTO(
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
        } get Usuarios.id
    }

    fun actualizar(id: Long, u: UsuariosDTO): Int {
        return try {
            transaction {
                Usuarios.update({ Usuarios.id eq id }) {
                    it[role] = u.role
                    it[nombre] = u.name
                    it[email] = u.email
                    // Solo hasheamos si la contraseña no parece ser ya un hash o si se provee una nueva
                    if (u.password_hash.isNotEmpty()) {
                        it[password] = PasswordManager.hash(u.password_hash)
                    }
                    it[phone] = u.phone
                    it[avatarUrl] = u.avatarUrl
                }
            }
        } catch (e: Exception) {
            println("Error al actualizar: ${e.message}")
            0 // Retorna 0 si hubo un error de base de datos
        }
    }

    fun actualizarPerfil(email: String, req: ActualizarUsuarioRequest) = transaction {
        Usuarios.update({ Usuarios.email eq email }) {
            it[nombre] = req.name
            it[phone] = req.phone
            it[avatarUrl] = req.avatarUrl
        }
    }

    fun seleccionarTodos() = transaction {
        Usuarios.selectAll().map { it.toUsuariosDTO() }
    }

    fun seleccionarPorId(id: Long) = transaction {
        Usuarios.selectAll().where { Usuarios.id eq id }
            .map { it.toUsuariosDTO() }
            .singleOrNull()
    }

    fun seleccionarPorEmail(email: String): UsuariosDTO? = transaction {
        Usuarios.selectAll().where { Usuarios.email eq email }
            .map { it.toUsuariosDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Long) = transaction {
        Usuarios.deleteWhere { Usuarios.id eq id }
    }

    fun resultRowToDTO(row: ResultRow) = row.toUsuariosDTO()
}