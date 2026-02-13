package com.ProjV.data

import com.ProjV.domain.TagsDTO
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

/**
 * Data Access Object for managing property tags/amenities
 *
 * This DAO handles CRUD operations for tags that can be
 * assigned to properties (e.g., "Elevator", "Terrace", "Parking")
 */
object TagsDAO {

    /**
     * Maps a database ResultRow to a TagsDTO
     *
     * @param row The database row to convert
     * @return A populated TagsDTO instance
     */
    private fun ResultRow.toTagsDTO() = TagsDTO(
        id = this[Tags.id],
        name = this[Tags.tagName],
    )

    /**
     * Inserts a new tag into the database
     *
     * @param tag The tag data to insert
     * @return The generated ID of the newly created tag
     * @throws SQLException if tag name already exists (unique constraint)
     */
    fun insertTag(tag: TagsDTO) = transaction {
        Tags.insert {
            it[tagName] = tag.name
        } get Tags.id
    }

    /**
     * Updates an existing tag's name
     *
     * @param id The ID of the tag to update
     * @param tag The new tag data
     * @return Number of rows updated (should be 1 if successful)
     */
    fun updateTag(id: Long, tag: TagsDTO) = transaction {
        Tags.update({ Tags.id eq id }) {
            it[tagName] = tag.name
        }
    }

    /**
     * Retrieves all tags from the database
     *
     * @return List of all TagsDTO objects
     */
    fun getAllTags() = transaction {
        Tags.selectAll().map { it.toTagsDTO() }
    }

    /**
     * Retrieves a specific tag by its ID
     *
     * @param id The ID of the tag to find
     * @return The TagsDTO if found, null otherwise
     */
    fun getTagById(id: Long) = transaction {
        Tags.selectAll().where { Tags.id eq id }
            .map { it.toTagsDTO() }
            .singleOrNull()
    }

    /**
     * Deletes a tag from the database
     *
     * Note: Tags cannot be deleted if they are assigned to any properties
     * due to the RESTRICT foreign key constraint in property_tags table.
     *
     * @param id The ID of the tag to delete
     * @return Number of rows deleted (1 if successful, 0 if not found)
     * @throws SQLException if tag is still assigned to properties
     */
    fun deleteTag(id: Long) = transaction {
        Tags.deleteWhere { Tags.id eq id }
    }
}