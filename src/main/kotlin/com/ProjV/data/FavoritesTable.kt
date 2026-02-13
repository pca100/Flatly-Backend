package com.ProjV.data

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Favoritos : Table("favorites") {
    val userId = long("user_id")
        .references(Usuarios.id, onDelete = ReferenceOption.CASCADE)
    val propertyId = long("property_id")
        .references(Propiedades.id, onDelete = ReferenceOption.CASCADE)
    val createdAt = datetime("created_at")
        .clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(userId, propertyId)
}