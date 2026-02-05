package com.ProjV.domain.request

import kotlinx.serialization.Serializable

@Serializable
data class ActualizarUsuarioRequest(
    val name: String,
    val phone: String,
    val avatarUrl: String
)