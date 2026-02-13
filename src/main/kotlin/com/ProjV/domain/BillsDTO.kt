package com.ProjV.domain

import com.ProjV.data.BillStatus
import com.ProjV.data.BillType
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.LocalDate

@Serializable
data class BillsDTO(
    val id: Long,
    val household_id: Long,
    val type: BillType,//en facturas table
    val amount_total: Double,//decimal
    val period_year: Int,//small int
    val period_month: Int,//tinyint
    @Serializable(with = LocalDateSerializer::class)
    //El ? es porque el dueño puede no poner fecha limite
    val due_date: LocalDate,
    val created_by: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val created_at: LocalDateTime,
    val status: BillStatus = BillStatus.PENDING,

    // RELACIÓN
    val splits: List<BillSplitDTO>? = null
)