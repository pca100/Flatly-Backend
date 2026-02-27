package com.ProjV.plugins

import com.ProjV.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    // 1. Borramos el install(Sessions) de aquí porque ya debería estar en configureSecurity
    routing {
        propertiesRouting()
        usuarioRouting()
        studentRouting()
        ownerRouting()
        adminRouting()
    }
}