package com.ProjV.domain

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class PropertyImageDTO(
    val id: Long,
    val propertyId: Long,
    val url: String,
    val orderIndex: Int = 0,
    val isMain: Boolean = false,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime
)