package com.ProjV.domain

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
class HouseholdsDTO (
    val id: Long,
    val name: String,
    val createdBy: Long,
    val property_id: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val householdsCreatedAt: LocalDateTime
)