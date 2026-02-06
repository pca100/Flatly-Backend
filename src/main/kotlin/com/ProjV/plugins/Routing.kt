package com.ProjV.plugins

import com.ProjV.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        // Registramos las rutas de usuarios
        usuarioRouting()

        // Rutas específicas por rol
        studentRouting()  // Solo para estudiantes
        ownerRouting()    // Solo para propietarios
        adminRouting()    // Solo para administradores
    }
}