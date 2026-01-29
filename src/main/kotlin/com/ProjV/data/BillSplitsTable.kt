package com.ProjV.data

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object BillSplits : Table("bill_splits") {
    val billId = long("bill_id")
        .references(Facturas.id, onDelete = ReferenceOption.CASCADE)
    val userId = long("user_id")
        .references(Usuarios.id, onDelete = ReferenceOption.CASCADE)
    val amount = double("amount")

    override val primaryKey = PrimaryKey(billId, userId)
}