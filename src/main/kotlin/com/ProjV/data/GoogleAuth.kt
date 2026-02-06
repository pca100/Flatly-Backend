package com.ProjV.data

import kotlinx.serialization.Serializable

// Respuesta cuando intercambiamos el code por accesstoken
@Serializable
data class GoogleTokenResponse(
    val accesstoken: String,
    val expiresin: Int,
    val tokentype: String,
    val refreshtoken: String? = null
)

// Información del usuario que devuelve Google
@Serializable
data class GoogleUserInfo(
    val id: String,       // ID único del usuario en Google
    val email: String,      // Email del usuario
    val name: String,      // Nombre completo
    val picture: String? = null // URL del avatar (opcional)
)

// Respuesta que devolvemos al frontend con la URL de Google
@Serializable
data class GoogleAuthUrlResponse(
     val authurl: String
)