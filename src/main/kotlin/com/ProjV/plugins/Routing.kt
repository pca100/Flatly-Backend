package com.ProjV.plugins

import com.ProjV.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.client.HttpClient

fun Application.configureRouting(httpClient: HttpClient) {
    // Obtener configuración de Google OAuth
    val googleClientId = environment.config.property("google.clientId").getString()
    val googleClientSecret = environment.config.property("google.clientSecret").getString()
    val googleRedirectUri = environment.config.property("google.redirectUri").getString()

    routing {
        // Registramos las rutas de usuarios con los parámetros de Google
        usuarioRouting(googleClientId, googleClientSecret, googleRedirectUri, httpClient)

        // Rutas específicas por rol
        studentRouting()  // Solo para estudiantes
        ownerRouting()    // Solo para propietarios
        adminRouting()    // Solo para administradores
    }
}