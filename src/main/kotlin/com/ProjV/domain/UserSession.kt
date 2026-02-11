package com.ProjV.domain

import ch.qos.logback.core.subst.Token
import com.ProjV.data.Role
import kotlinx.serialization.Serializable

@Serializable
data class UserSession(
    val email: String,
    val id: Long? = null,
    val role: Role
)