package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDate  
import java.time.LocalDateTime

object Facturas : Table("bills") {
    val id = long("id").autoIncrement()
    val householdId = long("household_id")
    val type = enumerationByName("type", 50, Type::class)
    val Totalamount = double("amount_total")
    val periodYear = integer("period_year")
    val periodMonth = integer("period_month")

    val dueDate = date("due_date").clientDefault { LocalDate.now() }
    val createdBillsBy = long("created_by")
    val createdBillsAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    val status = enumerationByName("status", 20, BillStatus::class)
        .default(BillStatus.PENDING)

    override val primaryKey = PrimaryKey(id)
}

enum class Type {
    RENT,
    ELECTRICITY,
    WATER,
    INTERNET,
    OTHER
}
enum class BillStatus {
    PENDING,
    PAID,
    OVERDUE
}