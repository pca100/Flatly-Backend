package com.ProjV.data

import com.ProjV.domain.PropertiesDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import kotlin.toBigDecimal

/**
 * Data Access Object for managing property listings
 *
 * This DAO handles all database operations related to properties,
 * including CRUD operations and specialized queries for search/filtering.
 */
object PropertiesDAO {

    /**
     * Maps a database ResultRow to a PropertiesDTO
     *
     * @param row The database row to convert
     * @return A populated PropertiesDTO instance
     */
    private fun ResultRow.toPropertyDTO() = PropertiesDTO(
        id = this[Properties.id],
        ownerId = this[Properties.ownerId],
        title = this[Properties.title],
        description = this[Properties.description],
        priceMonth = this[Properties.priceMonth].toDouble(),
        city = this[Properties.city],
        zone = this[Properties.zone],
        rooms = this[Properties.rooms],
        expensesIncluded = this[Properties.expensesIncluded],
        propertiesCreatedAt = this[Properties.createdAt],
        latitude = this[Properties.latitude]?.toDouble(),
        longitude = this[Properties.longitude]?.toDouble(),
        address = this[Properties.address],
        isAvailable = this[Properties.isAvailable],
        bathrooms = this[Properties.bathrooms],
        squareMeters = this[Properties.squareMeters],
        isFurnished = this[Properties.isFurnished],
    )

    /**
     * Inserts a new property listing into the database
     *
     * @param property The property data to insert
     * @return The generated ID of the newly created property
     */
    fun insertProperty(property: PropertiesDTO) = transaction {
        Properties.insert {
            it[ownerId] = property.ownerId
            it[title] = property.title
            it[description] = property.description
            it[priceMonth] = property.priceMonth.toBigDecimal()
            it[city] = property.city
            it[zone] = property.zone
            it[rooms] = property.rooms
            it[expensesIncluded] = property.expensesIncluded
            it[latitude] = property.latitude?.toBigDecimal()
            it[longitude] = property.longitude?.toBigDecimal()
            it[address] = property.address
            it[isAvailable] = property.isAvailable
            it[bathrooms] = property.bathrooms
            it[squareMeters] = property.squareMeters
            it[isFurnished] = property.isFurnished
        } get Properties.id
    }

    /**
     * Updates an existing property's information
     *
     * @param id The ID of the property to update
     * @param property The new property data
     * @return Number of rows updated (should be 1 if successful)
     */
    fun updateProperty(id: Long, property: PropertiesDTO) = transaction {
        Properties.update({ Properties.id eq id }) {
            it[ownerId] = property.ownerId
            it[title] = property.title
            it[description] = property.description
            it[priceMonth] = property.priceMonth.toBigDecimal()
            it[city] = property.city
            it[zone] = property.zone
            it[rooms] = property.rooms
            it[expensesIncluded] = property.expensesIncluded
            it[latitude] = property.latitude?.toBigDecimal()
            it[longitude] = property.longitude?.toBigDecimal()
            it[address] = property.address
            it[isAvailable] = property.isAvailable
            it[bathrooms] = property.bathrooms
            it[squareMeters] = property.squareMeters
            it[isFurnished] = property.isFurnished
        }
    }

    /**
     * Retrieves all properties from the database
     *
     * @return List of all PropertiesDTO objects
     */
    fun getAllProperties() = transaction {
        Properties.selectAll().map { it.toPropertyDTO() }
    }

    /**
     * Retrieves a specific property by its ID
     *
     * @param id The ID of the property to find
     * @return The PropertiesDTO if found, null otherwise
     */
    fun getPropertyById(id: Long) = transaction {
        Properties.selectAll().where { Properties.id eq id }
            .map { it.toPropertyDTO() }
            .singleOrNull()
    }

    /**
     * Retrieves all properties owned by a specific user
     *
     * This is useful for the "My Properties" view in the owner dashboard
     *
     * @param ownerId The ID of the owner
     * @return List of properties belonging to this owner
     */
    fun getPropertiesByOwnerId(ownerId: Long): List<PropertiesDTO> = transaction {
        Properties.selectAll().where { Properties.ownerId eq ownerId }
            .map { it.toPropertyDTO() }
    }

    /**
     * Deletes a property from the database
     *
     * Note: This will cascade delete associated records like images,
     * tags, and favorites due to foreign key constraints.
     *
     * @param id The ID of the property to delete
     * @return Number of rows deleted (1 if successful, 0 if not found)
     */
    fun deleteProperty(id: Long) = transaction {
        Properties.deleteWhere { Properties.id eq id }
    }

    /**
     * Helper function to expose the mapping function for joins
     *
     * This allows other DAOs to convert ResultRows to PropertiesDTO
     * when performing JOIN operations.
     *
     * @param row The ResultRow to convert
     * @return A PropertiesDTO instance
     */
    fun resultRowToDTO(row: ResultRow) = row.toPropertyDTO()

    /**
     * Finds a property by its geographic coordinates
     *
     * This is useful for preventing duplicate listings at the same location
     * and for location-based searches.
     *
     * @param lat Latitude coordinate
     * @param lon Longitude coordinate
     * @return The PropertiesDTO if found, null otherwise
     */
    fun getPropertyByCoordinates(lat: Double, lon: Double): PropertiesDTO? = transaction {
        Properties.selectAll().where {
            (Properties.latitude eq lat.toBigDecimal()) and
                    (Properties.longitude eq lon.toBigDecimal())
        }
            .map { it.toPropertyDTO() }
            .singleOrNull()
    }
}