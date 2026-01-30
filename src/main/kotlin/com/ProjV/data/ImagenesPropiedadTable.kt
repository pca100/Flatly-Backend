package com.ProjV.data

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object PropertyImages : Table("property_images") {
    val id = long("id").autoIncrement()
    val propertyId = long("property_id")
        .references(Propiedades.id, onDelete = ReferenceOption.CASCADE)
    val url = varchar("url", 255)
    val orderIndex = integer("order_index").default(0)
    val isMain = bool("is_main").default(false)
    val createdAt = datetime("created_at")
        .clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(id)
}