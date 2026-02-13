package com.ProjV.domain.request

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserRequest(
    val name: String,
    val phone: String,
    val avatarUrl: String
)