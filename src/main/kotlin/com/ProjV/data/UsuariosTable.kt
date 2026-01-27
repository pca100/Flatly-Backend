package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date

object Usuarios : Table("users") {
    val id = long("id").autoIncrement()
    val role = enumerationByName("role", 50, Role::class)
    val nombre = varchar("name", 120)
    val email = varchar("email", 180).uniqueIndex()
    val password = varchar("password_hash", 255)
    val createdUserAt = date("created_at")

    override val primaryKey = PrimaryKey(id)
}
enum class Role {
    STUDENT,
    OWNER
}
