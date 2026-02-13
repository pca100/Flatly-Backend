package com.ProjV.data

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object HouseholdMembers : Table("household_members") {  // ✅ Cambiar nombre
    val householdId = long("household_id")
        .references(Households.id, onDelete = ReferenceOption.CASCADE)
    val userId = long("user_id")
        .references(Users.id, onDelete = ReferenceOption.CASCADE)
    val joinedAt = datetime("joined_at")
        .clientDefault { LocalDateTime.now() }
    override val primaryKey = PrimaryKey(householdId, userId)
}