package com.ProjV.domain

import kotlinx.serialization.Serializable

@Serializable
data class PropertyTagsDTO(
    val propertyId: Long,
    val tagId: Long,
)