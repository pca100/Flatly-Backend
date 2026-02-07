package com.ProjV.plugins

import com.ProjV.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        // User routes (includes Firebase authentication)
        usuarioRouting()

        // Role-specific routes
        studentRouting()  // Only for students
        ownerRouting()    // Only for owners
        adminRouting()    // Only for administrators
    }
}