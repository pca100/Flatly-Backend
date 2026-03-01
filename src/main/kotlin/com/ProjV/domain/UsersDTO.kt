package com.ProjV.domain

import com.ProjV.data.BillType
import com.ProjV.data.Role
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class UsersDTO(
    val id: Long? = null,
    val role: Role,
    val name: String,
    val email: String,
    val password_hash: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val created_at: LocalDateTime,

    val phone: String? = null,
    val avatarUrl: String? = null
)

@Serializable
data class CreateBillRequest(
    val type: BillType,
    val amountTotal: Double,
    val periodYear: Int,
    val periodMonth: Int,
    val dueDate: String,        // "2026-03-31"
    val splits: List<SplitRequest>
)

@Serializable
data class SplitRequest(
    val userId: Long,
    val amount: Double
)