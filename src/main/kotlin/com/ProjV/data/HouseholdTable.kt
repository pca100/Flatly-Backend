package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import org.jetbrains.exposed.sql.ReferenceOption

object Households : Table("households") {
    val id = long("id").autoIncrement()
    val name = varchar("name", 120)
    val createdBy = long("created_by")
        .references(Users.id, onDelete = ReferenceOption.RESTRICT)
    val property_id = long("property_id")
        .references(Properties.id, onDelete = ReferenceOption.SET_NULL)
        .nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(id)
}