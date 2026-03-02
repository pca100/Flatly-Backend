package com.ProjV.data

import com.ProjV.domain.HouseholdsDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

/**
 * Data Access Object for managing households
 *
 * This DAO handles database operations for household groups,
 * which are collections of users sharing expenses together.
 */
object HouseholdDAO {

    /**
     * Maps a database ResultRow to a HouseholdsDTO
     *
     * @param row The database row to convert
     * @return A populated HouseholdsDTO instance
     */
    private fun ResultRow.toHouseholdDTO() = HouseholdsDTO(
        id = this[Households.id],
        name = this[Households.name],
        createdBy = this[Households.createdBy],
        property_id = this[Households.property_id],   // ya es Long? porque la columna es nullable
        householdsCreatedAt = this[Households.createdAt],
    )

    /**
     * Inserts a new household into the database
     *
     * The user who creates the household should typically be added
     * as the first member via HouseholdMemberDAO after creation.
     *
     * @param household The household data to insert
     * @return The generated ID of the newly created household
     */
    fun insertHousehold(household: HouseholdsDTO) = transaction {
        Households.insert {
            it[name] = household.name
            it[createdBy] = household.createdBy
            it[property_id] = household.property_id   // Long? encaja con columna nullable
        } get Households.id
    }

    /**
     * Updates an existing household's information
     *
     * Typically used to rename a household or update its associated property
     *
     * @param household The household data with updated values
     * @return Number of rows updated (should be 1 if successful)
     */
    fun updateHousehold(household: HouseholdsDTO) = transaction {
        Households.update({ Households.id eq household.id }) {
            it[name] = household.name
            it[createdBy] = household.createdBy
        }
    }

    /**
     * Retrieves all households from the database
     *
     * @return List of all HouseholdsDTO objects
     */
    fun getAllHouseholds() = transaction {
        Households.selectAll().map { it.toHouseholdDTO() }
    }

    /**
     * Retrieves a specific household by its ID
     *
     * @param id The ID of the household to find
     * @return The HouseholdsDTO if found, null otherwise
     */
    fun getHouseholdById(id: Long) = transaction {
        Households.selectAll().where { Households.id eq id }
            .map { it.toHouseholdDTO() }
            .singleOrNull()
    }

    /**
     * Deletes a household from the database
     *
     * WARNING: This will cascade delete all associated records:
     * - All household members will be removed
     * - All bills/expenses will be deleted
     * - All bill splits will be deleted
     *
     * This is a destructive operation and should only be performed
     * by the household creator or an administrator.
     *
     * @param householdId The ID of the household to delete
     * @return true if the household was deleted, false if not found
     */
    fun deleteHousehold(householdId: Long): Boolean {
        return try {
            transaction {
                val rowsDeleted = Households.deleteWhere { Households.id eq householdId }
                rowsDeleted > 0
            }
        } catch (e: Exception) {
            println("Error deleting household: ${e.message}")
            false
        }
    }

    /**
     * Retrieves a household linked to a specific property
     *
     * @param propertyId The ID of the property
     * @return The HouseholdsDTO if found, null otherwise
     */
    fun getHouseholdByPropertyId(propertyId: Long): HouseholdsDTO? = transaction {
        Households.selectAll().where { Households.property_id eq propertyId }
            .map { it.toHouseholdDTO() }
            .singleOrNull()
    }
}