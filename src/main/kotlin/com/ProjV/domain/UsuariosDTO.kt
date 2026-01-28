package com.ProjV.domain

import com.ProjV.data.Role
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class UsuariosDTO(
    val id: Long,
    val role: Role,
    val name: String,
    val email: String,
    val password_hash: String,
    @Serializable(with = LocalDateSerializer::class) // Indicamos el traductor
    val created_at: LocalDateTime
)