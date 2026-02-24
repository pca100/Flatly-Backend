package com.ProjV.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.http.*

fun Application.configureHTTP() {
    install(CORS) {
        // Añade explícitamente la IP desde la que se abre el navegador (la de la captura)
        allowHost("localhost:4200")
        allowHost("localhost:4200")
        allowHost("localhost:4200")

        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)

        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)

        allowCredentials = true // Vital para que viajen las cookies
        exposeHeader(HttpHeaders.SetCookie)
    }
}