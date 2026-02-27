package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Properties : Table("properties") {

    val id = long("id").autoIncrement()
    val ownerId = long("owner_id").autoIncrement()

    val title = varchar("title", 150)
    val description = text("description").nullable()

    val priceMonth = decimal("price_month", 10, 2)

    val city = varchar("city", 80)
    val zone = varchar("zone", 120)

    val rooms = integer("rooms")  // o short si prefieres
    val expensesIncluded = bool("expenses_included")
    //esto sirve para que automaticamente se asigne la fecha actual al registro de created_at
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    val latitude = decimal("latitude", 10, 8).nullable()
    val longitude = decimal("longitude", 11, 8).nullable()
    val address = varchar("address", 255).nullable()
    val isAvailable = bool("is_available").default(true)
    val bathrooms = integer("bathrooms").default(1)
    val squareMeters = integer("square_meters").nullable()
    val isFurnished = bool("is_furnished").default(false)

    override val primaryKey = PrimaryKey(id)
}


