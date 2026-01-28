package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Hogares : Table("households") {

    val id = long("id").autoIncrement()
    val name = varchar("name", 50)
    val createdBy = long("created_by")
    val property_id = long("property_id")
    val householdsCreatedAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(Propiedades.id)

}