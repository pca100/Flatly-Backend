package com.ProjV.data

import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.math.BigDecimal
import java.time.LocalDateTime

object Propiedades : Table("properties") {

    val id = long("id").autoIncrement()
    val ownerId = long("owner_id")

    val title = varchar("title", 150)
    val description = text("description").nullable()

    val priceMonth = double("price_month")

    val city = varchar("city", 80)
    val zone = varchar("zone", 120)

    val rooms = integer("rooms")
    val expensesIncluded = bool("expenses_included")
    //esto sirve para que automaticamente se asigne la fecha actual al registro de created_at
    val propiertiesCreatedAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    override val primaryKey = PrimaryKey(id)
}


