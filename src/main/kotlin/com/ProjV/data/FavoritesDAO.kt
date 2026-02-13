package com.ProjV.data

import com.ProjV.domain.PropertiesDTO
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Data Access Object for managing user favorites
 *
 * This DAO handles the relationship between users and their favorited
 * properties, allowing students to bookmark properties they're interested in.
 */
object FavoritesDAO {

    /**
     * Adds a property to a user's favorites list
     *
     * @param userId The ID of the user favoriting the property
     * @param propertyId The ID of the property to favorite
     * @throws SQLException if the favorite already exists (primary key violation)
     */
    fun addFavorite(userId: Long, propertyId: Long) = transaction {
        Favorites.insert {
            it[Favorites.userId] = userId
            it[Favorites.propertyId] = propertyId
        }
    }

    /**
     * Removes a property from a user's favorites list
     *
     * @param userId The ID of the user
     * @param propertyId The ID of the property to unfavorite
     * @return Number of rows deleted (1 if removed, 0 if wasn't favorited)
     */
    fun removeFavorite(userId: Long, propertyId: Long) = transaction {
        Favorites.deleteWhere {
            (Favorites.userId eq userId) and (Favorites.propertyId eq propertyId)
        }
    }

    /**
     * Checks if a property is in a user's favorites
     *
     * @param userId The ID of the user
     * @param propertyId The ID of the property
     * @return true if the property is favorited, false otherwise
     */
    fun isFavorite(userId: Long, propertyId: Long): Boolean = transaction {
        Favorites.selectAll().where {
            (Favorites.userId eq userId) and (Favorites.propertyId eq propertyId)
        }.count() > 0
    }

    /**
     * Retrieves all favorited properties for a specific user
     *
     * This performs a JOIN between favorites and properties tables
     * to return full property details.
     *
     * @param userId The ID of the user
     * @return List of PropertiesDTO that the user has favorited
     */
    fun getFavoritesByUser(userId: Long): List<PropertiesDTO> = transaction {
        (Favorites innerJoin Properties)
            .selectAll().where { Favorites.userId eq userId }
            .map { PropertiesDAO.resultRowToDTO(it) }
    }

    /**
     * Counts how many users have favorited a specific property
     *
     * This can be useful for showing popularity metrics
     * (e.g., "12 students have saved this property")
     *
     * @param propertyId The ID of the property
     * @return Number of users who have favorited this property
     */
    fun getFavoriteCount(propertyId: Long): Long = transaction {
        Favorites.selectAll().where { Favorites.propertyId eq propertyId }.count()
    }
}