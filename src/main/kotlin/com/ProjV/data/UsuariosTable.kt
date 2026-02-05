package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import kotlinx.serialization.Serializable

object Usuarios : Table("users") {
    val id = long("id").autoIncrement()
    val role = enumerationByName("role", 50, Role::class)
    val nombre = varchar("name", 120)
    val email = varchar("email", 180).uniqueIndex()
    val password = varchar("password_hash", 255)
    val createdUserAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    val phone = varchar("phone", 20).nullable()
    val avatarUrl = varchar("avatar_url", 255).nullable()

    override val primaryKey = PrimaryKey(id)
}
@Serializable
enum class Role {
    STUDENT,
    OWNER
}
 // podriamos poner un rol admin para gestionar y poder leer toda la informacion desde la api
