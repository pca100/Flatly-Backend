package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.javatime.date

object Usuarios : Table("users") {
    val id: Column<Int> = integer("id").autoIncrement()
    val role = enumerationByName("role", 50, Role::class)
    val nombre: Column<String> = varchar("name", 120)
    val email: Column<String> = varchar("email", 180).uniqueIndex()
    val password: Column<String> = varchar("password_hash", 255)
    val created_at: Column<java.time.LocalDate> = date("created_at")

    override val primaryKey = PrimaryKey(id)
}
enum class Role {
    STUDENT,
    OWNER
}
