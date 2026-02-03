package com.ProjV.com.ProjV.domain.request

import kotlinx.serialization.Serializable
import javax.naming.Name

@Serializable
data class RegisterRequest (
    val email: String,
    val password: String,
    val name: String
)
