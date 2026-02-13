package com.ProjV.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Database table definition for bills/expenses
 *
 * Stores information about household bills including rent, utilities,
 * and other shared expenses that need to be split among members.
 */
object Bills : Table("bills") {
    /** Unique identifier for the bill */
    val id = long("id").autoIncrement()

    /** Reference to the household this bill belongs to */
    val householdId = long("household_id")

    /** Category/type of the bill (rent, electricity, etc.) */
    val type = enumerationByName("type", 50, BillType::class)

    /** Total amount of the bill before splitting */
    val totalAmount = double("amount_total")

    /** Year this bill corresponds to */
    val periodYear = integer("period_year")

    /** Month this bill corresponds to (1-12) */
    val periodMonth = integer("period_month")

    /** Due date for payment (optional) */
    val dueDate = date("due_date").clientDefault { LocalDate.now() }

    /** User who created/registered this bill */
    val createdBy = long("created_by")

    /** Timestamp when the bill was created in the system */
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }

    /** Current payment status of the bill */
    val status = enumerationByName("status", 20, BillStatus::class)
        .default(BillStatus.PENDING)

    override val primaryKey = PrimaryKey(id)
}

/**
 * Enumeration of bill types/categories
 *
 * Defines the different types of expenses that can be tracked
 * in the household expense management system.
 */
enum class BillType {
    /** Monthly rent payment */
    RENT,

    /** Electricity bill */
    ELECTRICITY,

    /** Water bill */
    WATER,

    /** Internet/WiFi service */
    INTERNET,

    /** Any other type of expense not covered above */
    OTHER
}

/**
 * Enumeration of bill payment statuses
 *
 * Tracks the current state of a bill in its payment lifecycle.
 */
enum class BillStatus {
    /** Bill has been created but not yet paid */
    PENDING,

    /** Bill has been fully paid */
    PAID,

    /** Bill is past its due date and still unpaid */
    OVERDUE
}