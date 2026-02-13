package com.ProjV.data

import com.ProjV.domain.UsersDTO
import com.ProjV.domain.request.UpdateUserRequest
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Data Access Object for managing user accounts
 *
 * This DAO handles all database operations related to users, including
 * authentication, profile management, and user queries.
 */
object UsersDAO {

    /**
     * Maps a database ResultRow to a UsersDTO
     *
     * @param row The database row to convert
     * @return A populated UsersDTO instance with all user data
     */
    fun ResultRow.toUserDTO() = UsersDTO(
        id = this[Users.id],
        role = this[Users.role],
        name = this[Users.name],
        email = this[Users.email],
        password_hash = this[Users.password],
        created_at = this[Users.createdAt],
        phone = this[Users.phone],
        avatarUrl = this[Users.avatarUrl]
    )

    /**
     * Inserts a new user into the database
     *
     * @param user The user data to insert
     * @return The generated ID of the newly created user
     * @throws SQLException if email already exists (unique constraint violation)
     */
    fun insertUser(user: UsersDTO): Long = transaction {
        Users.insert {
            it[name] = user.name
            it[email] = user.email
            it[password] = user.password_hash
            it[role] = user.role
            it[createdAt] = user.created_at
            it[phone] = user.phone
            it[avatarUrl] = user.avatarUrl
        } get Users.id
    }

    /**
     * Retrieves all users from the database
     *
     * @return List of all UsersDTO objects
     */
    fun getAllUsers(): List<UsersDTO> = transaction {
        Users.selectAll().map { it.toUserDTO() }
    }

    /**
     * Retrieves a specific user by their ID
     *
     * @param id The ID of the user to find
     * @return The UsersDTO if found, null otherwise
     */
    fun getUserById(id: Long): UsersDTO? = transaction {
        Users.selectAll().where { Users.id eq id }
            .map { it.toUserDTO() }
            .singleOrNull()
    }

    /**
     * Retrieves a specific user by their email address
     *
     * This is commonly used for authentication and login verification
     *
     * @param email The email address to search for
     * @return The UsersDTO if found, null otherwise
     */
    fun getUserByEmail(email: String): UsersDTO? = transaction {
        Users.selectAll().where { Users.email eq email }
            .map { it.toUserDTO() }
            .singleOrNull()
    }

    /**
     * Deletes a user from the database
     *
     * Note: This will cascade delete associated records like favorites,
     * household memberships, etc. due to foreign key constraints.
     *
     * @param id The ID of the user to delete
     * @return Number of rows deleted (1 if successful, 0 if user not found)
     */
    fun deleteUser(id: Long): Int = transaction {
        Users.deleteWhere { Users.id eq id }
    }

    /**
     * Updates a user's profile information
     *
     * Only updates the fields provided in the request (name, phone, avatar).
     * Email and password are NOT updated through this method.
     *
     * @param email The email of the user to update (used as identifier)
     * @param req The update request containing new values
     * @return Number of rows updated (1 if successful, 0 if user not found)
     */
    fun updateProfile(email: String, req: UpdateUserRequest): Int = transaction {
        Users.update({ Users.email eq email }) {
            it[name] = req.name
            it[phone] = req.phone
            it[avatarUrl] = req.avatarUrl
        }
    }

    /**
     * Updates a user's role in the system
     *
     * This is typically only called by administrators to promote/demote users.
     * For example: upgrading a STUDENT to OWNER, or vice versa.
     *
     * @param userId The ID of the user whose role should be changed
     * @param newRole The new role to assign
     * @return true if the role was updated, false if user not found
     */
    fun updateRole(userId: Long, newRole: Role): Boolean {
        return try {
            transaction {
                val rowsUpdated = Users.update({ Users.id eq userId }) {
                    it[role] = newRole
                }
                rowsUpdated > 0
            }
        } catch (e: Exception) {
            println("Error updating role: ${e.message}")
            false
        }
    }
}