package com.ProjV.data

import com.ProjV.domain.PropertyTagsDTO
import com.ProjV.domain.TagsDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Data Access Object for managing property-tag associations
 *
 * This DAO handles the many-to-many relationship between properties
 * and their tags/amenities (e.g., assigning "Elevator" and "Terrace" to a property).
 */
object PropertyTagsDAO {

    /**
     * Maps a database ResultRow to a TagsOfPropertyDTO
     *
     * @param row The database row to convert
     * @return A populated TagsOfPropertyDTO instance
     */
    private fun ResultRow.toPropertyTagDTO() = PropertyTagsDTO(
        propertyId = this[PropertyTags.propertyId],
        tagId = this[PropertyTags.tagId],
    )

    /**
     * Adds a tag to a property
     *
     * @param propertyId The ID of the property
     * @param tagId The ID of the tag to add
     * @throws SQLException if the tag is already assigned (primary key violation)
     */
    fun addTagToProperty(propertyId: Long, tagId: Long) = transaction {
        PropertyTags.insert {
            it[PropertyTags.propertyId] = propertyId
            it[PropertyTags.tagId] = tagId
        }
    }

    /**
     * Removes a tag from a property
     *
     * @param propertyId The ID of the property
     * @param tagId The ID of the tag to remove
     * @return Number of rows deleted (1 if removed, 0 if wasn't assigned)
     */
    fun removeTagFromProperty(propertyId: Long, tagId: Long) = transaction {
        PropertyTags.deleteWhere {
            (PropertyTags.propertyId eq propertyId) and (PropertyTags.tagId eq tagId)
        }
    }

    /**
     * Retrieves all tags assigned to a specific property
     *
     * This performs a JOIN between property_tags and tags tables
     * to return full tag details.
     *
     * @param propertyId The ID of the property
     * @return List of TagsDTO representing the property's amenities
     */
    fun getTagsByProperty(propertyId: Long): List<TagsDTO> = transaction {
        (PropertyTags innerJoin Tags)
            .selectAll().where { PropertyTags.propertyId eq propertyId }
            .map {
                TagsDTO(
                    id = it[Tags.id],
                    name = it[Tags.tagName]
                )
            }
    }

    /**
     * Retrieves all properties that have a specific tag
     *
     * This is useful for search functionality (e.g., "Find all properties with Elevator")
     *
     * @param tagId The ID of the tag
     * @return List of property IDs that have this tag
     */
    fun getPropertiesByTag(tagId: Long): List<Long> = transaction {
        PropertyTags.selectAll().where { PropertyTags.tagId eq tagId }
            .map { it[PropertyTags.propertyId] }
    }

    /**
     * Replaces all tags for a property with a new set
     *
     * This is a transactional operation that:
     * 1. Removes all existing tags from the property
     * 2. Adds the new set of tags
     *
     * This is useful for bulk updates when editing property details.
     *
     * @param propertyId The ID of the property
     * @param tagIds List of tag IDs to assign to the property
     */
    fun setPropertyTags(propertyId: Long, tagIds: List<Long>) = transaction {
        // Remove all existing tags
        PropertyTags.deleteWhere { PropertyTags.propertyId eq propertyId }

        // Add new tags
        tagIds.forEach { tagId ->
            PropertyTags.insert {
                it[PropertyTags.propertyId] = propertyId
                it[PropertyTags.tagId] = tagId
            }
        }
    }
}