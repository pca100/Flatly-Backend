package com.ProjV.domain

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class HouseholdsDTO(
    val id: Long,
    val name: String,
    val createdBy: Long,
    val property_id: Long?,   // ← nullable
    @Serializable(with = LocalDateTimeSerializer::class)
    val householdsCreatedAt: LocalDateTime
)