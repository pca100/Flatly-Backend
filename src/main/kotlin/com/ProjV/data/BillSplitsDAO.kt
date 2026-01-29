package com.ProjV.data

import com.ProjV.domain.BillSplitDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object BillSplitsDAO {

    private fun ResultRow.toBillSplitDTO() = BillSplitDTO(
        billId = this[BillSplits.billId],
        userId = this[BillSplits.userId],
        amount = this[BillSplits.amount]
    )

    // Crear reparto de una factura
    fun createSplit(billId: Long, userId: Long, amount: Double) = transaction {
        BillSplits.insert {
            it[BillSplits.billId] = billId
            it[BillSplits.userId] = userId
            it[BillSplits.amount] = amount
        }
    }

    // Crear múltiples repartos a la vez
    fun createSplits(splits: List<BillSplitDTO>) = transaction {
        splits.forEach { split ->
            BillSplits.insert {
                it[billId] = split.billId
                it[userId] = split.userId
                it[amount] = split.amount
            }
        }
    }

    // Obtener repartos de una factura
    fun getSplitsByBill(billId: Long): List<BillSplitDTO> = transaction {
        BillSplits.select { BillSplits.billId eq billId }
            .map { it.toBillSplitDTO() }
    }

    // Obtener todas las facturas en las que participa un usuario
    fun getSplitsByUser(userId: Long): List<BillSplitDTO> = transaction {
        BillSplits.select { BillSplits.userId eq userId }
            .map { it.toBillSplitDTO() }
    }

    // Actualizar el reparto de un usuario en una factura
    fun updateSplit(billId: Long, userId: Long, newAmount: Double) = transaction {
        BillSplits.update({
            (BillSplits.billId eq billId) and (BillSplits.userId eq userId)
        }) {
            it[amount] = newAmount
        }
    }

    // Eliminar repartos de una factura
    fun deleteSplitsByBill(billId: Long) = transaction {
        BillSplits.deleteWhere { BillSplits.billId eq billId }
    }

    // Calcular cuánto debe un usuario en total
    fun getTotalDebtByUser(userId: Long): Double = transaction {
        BillSplits.select { BillSplits.userId eq userId }
            .sumOf { it[BillSplits.amount] }
    }
}