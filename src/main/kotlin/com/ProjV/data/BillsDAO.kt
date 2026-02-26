package com.ProjV.data

import com.ProjV.domain.BillsDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

/**
 * Data Access Object for managing bills/expenses
 *
 * This DAO handles all database operations related to household bills,
 * including creating, updating, retrieving, and deleting bill records.
 */
object BillsDAO {

    /**
     * Maps a database ResultRow to a BillsDTO
     *
     * @param row The database row to convert
     * @return A populated BillsDTO instance
     */
    private fun ResultRow.toBillsDTO() = BillsDTO(
        id = this[Bills.id],
        household_id = this[Bills.householdId],
        type = this[Bills.type],
        amount_total = this[Bills.totalAmount],
        period_year = this[Bills.periodYear],
        period_month = this[Bills.periodMonth],
        due_date = this[Bills.dueDate],
        created_by = this[Bills.createdBy],
        created_at = this[Bills.createdAt],
    )

    /**
     * Creates a new bill in the database
     *
     * @param bill The bill data to insert
     * @return The generated ID of the newly created bill
     */
    fun createBill(bill: BillsDTO) = transaction {
        Bills.insert {
            it[householdId] = bill.household_id
            it[type] = bill.type
            it[totalAmount] = bill.amount_total
            it[periodYear] = bill.period_year
            it[periodMonth] = bill.period_month
            it[dueDate] = bill.due_date
            it[createdBy] = bill.created_by
        } get Bills.id
    }

    /**
     * Updates an existing bill's information
     *
     * @param id The ID of the bill to update
     * @param bill The new bill data
     * @return Number of rows updated (should be 1 if successful)
     */
    fun updateBill(id: Long, bill: BillsDTO) = transaction {
        Bills.update({ Bills.id eq id }) {
            it[householdId] = bill.household_id
            it[type] = bill.type
            it[totalAmount] = bill.amount_total
            it[periodYear] = bill.period_year
            it[periodMonth] = bill.period_month
            it[dueDate] = bill.due_date
            it[createdBy] = bill.created_by
        }
    }

    /**
     * Retrieves all bills from the database
     *
     * @return List of all BillsDTO objects
     */
    fun getAllBills() = transaction {
        Bills.selectAll().map { it.toBillsDTO() }
    }

    /**
     * Retrieves a specific bill by its ID
     *
     * @param id The ID of the bill to find
     * @return The BillsDTO if found, null otherwise
     */
    fun getBillById(id: Long) = transaction {
        Bills.selectAll().where { Bills.id eq id }
            .map { it.toBillsDTO() }
            .singleOrNull()
    }

    /**
     * Deletes a bill from the database
     *
     * Note: This will cascade delete all associated bill splits
     * due to the foreign key constraint.
     *
     * @param id The ID of the bill to delete
     * @return Number of rows deleted (1 if successful, 0 if not found)
     */
    fun deleteBill(id: Long) = transaction {
        Bills.deleteWhere { Bills.id eq id }
    }

    fun getBillsByMemberUser(userId: Long): List<BillsDTO> = transaction {

        val householdId = HouseholdMemberDAO.getHouseholdsByUser(userId).firstOrNull()
            ?: return@transaction emptyList()

        Bills.selectAll().where { Bills.householdId eq householdId }
            .map { row ->
                // Usamos tu mapeador existente toBillsDTO()
                row.toBillsDTO()
            }
    }
}