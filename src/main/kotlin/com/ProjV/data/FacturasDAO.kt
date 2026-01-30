package com.ProjV.data

import com.ProjV.domain.FacturasDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object FacturasDAO {
    
    private fun ResultRow.toFacturasDTO() = FacturasDTO(
        id = this[Facturas.id],
        household_id = this[Facturas.householdId],
        type = this[Facturas.type],
        amount_total = this[Facturas.Totalamount],
        period_year = this[Facturas.periodYear],
        period_month = this[Facturas.periodMonth],
        due_date = this[Facturas.dueDate],
        created_by = this[Facturas.createdBillsBy],
        created_at = this[Facturas.createdBillsAt],
    )

    fun crearFactura(f: FacturasDTO) = transaction {
        Facturas.insert {
            it[householdId] = f.household_id
            it[type] = f.type
            it[Totalamount] = f.amount_total
            it[periodYear] = f.period_year
            it[periodMonth] = f.period_month
            it[dueDate] = f.due_date
            it[createdBillsBy] = f.created_by
        } get Facturas.id
    }

    fun actualizarFactura(id: Long, f: FacturasDTO) = transaction {
        Facturas.update({ Facturas.id eq id }) {
            it[householdId] = f.household_id
            it[type] = f.type
            it[Totalamount] = f.amount_total
            it[periodYear] = f.period_year
            it[periodMonth] = f.period_month
            it[dueDate] = f.due_date
            it[createdBillsBy] = f.created_by
        }
    }

    fun seleccionarTodasFacturas() = transaction {
        Facturas.selectAll().map { it.toFacturasDTO() }
    }

    fun seleccionarFacturaPorId(id: Long) = transaction {
        Facturas.selectAll().where { Facturas.id eq id }
            .map { it.toFacturasDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Long) = transaction {
        Facturas.deleteWhere { Facturas.id eq id }
    }
}