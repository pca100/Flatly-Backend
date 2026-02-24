package com.ProjV.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.http.*

fun Application.configureHTTP() {
    install(CORS) {
        // Añade explícitamente la IP desde la que se abre el navegador (la de la captura)
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200")

        //allowHost("localhost:8080", schemes = listOf("http", "https"))
        //allowHost("http", schemes = listOf("https"))

        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)

        allowCredentials = true // Vital para que viajen las cookies
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)

        exposeHeader(HttpHeaders.SetCookie)
    }
}