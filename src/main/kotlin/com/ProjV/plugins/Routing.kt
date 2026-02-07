package com.ProjV.plugins

import com.ProjV.domain.UserSession
import com.ProjV.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.Sessions
import io.ktor.server.sessions.cookie

fun Application.configureRouting() {
    routing {
        // User routes (includes Firebase authentication)
        usuarioRouting()

        // Role-specific routes
        studentRouting()  // Only for students
        ownerRouting()    // Only for owners
        adminRouting()    // Only for administrators
    }
    install(Sessions) {
        cookie<UserSession>("USER_SESSION") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 86400

            // Opcional: Cambiar el nombre para invalidar sesiones antiguas
            // cookie.name = "USER_SESSION_V2"
        }
    }
}