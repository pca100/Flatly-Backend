package com.ProjV.domain

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.javatime.Date
import java.time.LocalDateTime
import java.time.format.DecimalStyle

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
    @Serializable(with = LocalDateTimeSerializer::class)
    val propertiesCreatedAt: LocalDateTime,

    val latitude: Double?,
    val longitude: Double?,
    val address: String?,
    val isAvailable: Boolean = true,
    val bathrooms: Int = 1,
    val squareMeters: Int?,
    val isFurnished: Boolean = false,

    // RELACIONES
    val tags: List<TagsDTO>? = null,
    val images: List<PropertyImageDTO>? = null
)