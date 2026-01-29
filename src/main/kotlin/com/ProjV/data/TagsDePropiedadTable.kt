package com.ProjV.data

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object TagsDePropiedad : Table("property_tags") {
    val propertyId = long("property_id")
        .references(Propiedades.id, onDelete = ReferenceOption.CASCADE)
    val tagId = long("tag_id")
        .references(Tags.id, onDelete = ReferenceOption.RESTRICT)

    override val primaryKey = PrimaryKey(propertyId, tagId)
}