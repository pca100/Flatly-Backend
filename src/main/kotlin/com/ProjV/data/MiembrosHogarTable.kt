package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object MiembrosHogar : Table("household_members") {
    val householdId = long("household_id")
        .references(Hogares.id, onDelete = ReferenceOption.CASCADE)
    val userId = long("user_id")
        .references(Usuarios.id, onDelete = ReferenceOption.CASCADE)
    val joinedAt = datetime("joined_at")
        .clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(householdId, userId)
}