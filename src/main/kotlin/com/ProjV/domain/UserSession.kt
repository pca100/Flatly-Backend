package com.ProjV.domain

import kotlinx.serialization.Serializable

@Serializable
data class UserSession(
    val email: String,
    val id: Long? = null // Asegúrate de que tenga el signo '?'
)