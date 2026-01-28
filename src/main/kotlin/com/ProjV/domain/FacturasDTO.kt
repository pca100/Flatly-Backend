package com.ProjV.domain

import com.ProjV.data.Type
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class FacturasDTO(
    val id: Long,
    val household_id: Long,
    val type: Type,//en facturas table
    val amount_total: Double,//decimal
    val period_year: Int,//small int
    val period_month: Int,//tinyint
    @Serializable(with = LocalDateSerializer::class)
    val due_date: LocalDateTime,
    val created_by: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val created_at: LocalDateTime,
)