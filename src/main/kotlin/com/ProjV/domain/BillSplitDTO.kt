package com.ProjV.domain

import kotlinx.serialization.Serializable

@Serializable
data class BillSplitDTO(
    val billId: Long,
    val userId: Long,
    val amount: Double
)