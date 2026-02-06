package com.ProjV.domain

import com.ProjV.data.Role
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class UsuariosDTO(
    val id: Long? = null,
    val role: Role,
    val name: String,
    val email: String,
    val password_hash: String,
    @Serializable(with = LocalDateTimeSerializer::class) // Indicamos el traductor
    val created_at: LocalDateTime,

    val phone: String? = null,
    val avatarUrl: String? = null,
    val googleid: String?
)