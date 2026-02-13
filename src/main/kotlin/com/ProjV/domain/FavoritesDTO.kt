package com.ProjV.domain

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class FavoritesDTO(
    val userId: Long,
    val propertyId: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime
)