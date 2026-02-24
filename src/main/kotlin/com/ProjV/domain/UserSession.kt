package com.ProjV.domain

import ch.qos.logback.core.subst.Token
import com.ProjV.data.Role
import kotlinx.serialization.Serializable

@Serializable
data class UserSession(val id: Long?, val email: String, val role: Role)