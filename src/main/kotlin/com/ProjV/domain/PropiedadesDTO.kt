package com.ProjV.domain

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.javatime.Date
import java.time.LocalDate

@Serializable
data class PropiedadesDTO(
    val id: Long,
    val ownerId: Long,
    val title: String,
    val description: String?,
    val priceMonth: Double,
    val city: String,
    val zone: String,
    val rooms: Int,
    val expensesIncluded: Boolean,
    val propertiesCreatedAt: String,
)