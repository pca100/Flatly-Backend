package com.ProjV.domain

import kotlinx.serialization.Serializable

@Serializable
data class TagsDePropiedadDTO {
    val propertyId: Long,
    val tagId: Long,
}