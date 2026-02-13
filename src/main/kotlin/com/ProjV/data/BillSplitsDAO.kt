package com.ProjV.data

import com.ProjV.domain.BillSplitDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Data Access Object for managing bill splits between household members.
 *
 * This DAO handles the distribution of bills among users, tracking who owes
 * what amount for each bill in the system.
 */
object BillSplitsDAO {

    /**
     * Maps a database ResultRow to a BillSplitDTO
     *
     * @param row The database row to convert
     * @return A populated BillSplitDTO instance
     */
    private fun ResultRow.toBillSplitDTO() = BillSplitDTO(
        billId = this[BillSplits.billId],
        userId = this[BillSplits.userId],
        amount = this[BillSplits.amount]
    )

    /**
     * Creates a single bill split entry
     *
     * @param billId The ID of the bill being split
     * @param userId The ID of the user responsible for this portion
     * @param amount The amount this user owes
     */
    fun createSplit(billId: Long, userId: Long, amount: Double) = transaction {
        BillSplits.insert {
            it[BillSplits.billId] = billId
            it[BillSplits.userId] = userId
            it[BillSplits.amount] = amount
        }
    }

    /**
     * Creates multiple bill splits at once (batch operation)
     *
     * This is useful when creating a bill and immediately dividing it
     * among all household members.
     *
     * @param splits List of BillSplitDTO objects to insert
     */
    fun createSplits(splits: List<BillSplitDTO>) = transaction {
        splits.forEach { split ->
            BillSplits.insert {
                it[billId] = split.billId
                it[userId] = split.userId
                it[amount] = split.amount
            }
        }
    }

    /**
     * Retrieves all splits for a specific bill
     *
     * @param billId The ID of the bill
     * @return List of BillSplitDTO showing how the bill is divided
     */
    fun getSplitsByBill(billId: Long): List<BillSplitDTO> = transaction {
        BillSplits.selectAll().where { BillSplits.billId eq billId }
            .map { it.toBillSplitDTO() }
    }

    /**
     * Retrieves all bill splits for a specific user
     *
     * This shows all the bills a user is responsible for paying
     *
     * @param userId The ID of the user
     * @return List of BillSplitDTO representing the user's payment obligations
     */
    fun getSplitsByUser(userId: Long): List<BillSplitDTO> = transaction {
        BillSplits.selectAll().where { BillSplits.userId eq userId }
            .map { it.toBillSplitDTO() }
    }

    /**
     * Updates the amount a user owes for a specific bill
     *
     * @param billId The ID of the bill
     * @param userId The ID of the user
     * @param newAmount The new amount the user owes
     * @return Number of rows updated (should be 1 if successful)
     */
    fun updateSplit(billId: Long, userId: Long, newAmount: Double) = transaction {
        BillSplits.update({
            (BillSplits.billId eq billId) and (BillSplits.userId eq userId)
        }) {
            it[amount] = newAmount
        }
    }

    /**
     * Deletes all splits associated with a bill
     *
     * This is typically called when a bill is deleted or needs to be recalculated
     *
     * @param billId The ID of the bill whose splits should be removed
     * @return Number of splits deleted
     */
    fun deleteSplitsByBill(billId: Long) = transaction {
        BillSplits.deleteWhere { BillSplits.billId eq billId }
    }

    /**
     * Calculates the total debt for a user across all their bills
     *
     * @param userId The ID of the user
     * @return The total amount the user owes across all bills
     */
    fun getTotalDebtByUser(userId: Long): Double = transaction {
        BillSplits.selectAll().where { BillSplits.userId eq userId }
            .sumOf { it[BillSplits.amount] }
    }
}