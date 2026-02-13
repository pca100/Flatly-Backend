package com.ProjV.domain

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class HouseholdMembersDTO(
    val householdId: Long,
    val userId: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val joinedAt: LocalDateTime
)