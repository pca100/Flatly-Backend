package com.ProjV.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.http.*
import io.github.cdimascio.dotenv.dotenv

private val env = dotenv { ignoreIfMissing = true }

fun Application.configureHTTP() {
    install(CORS) {
        // Orígenes permitidos separados por comas, p. ej. "http://localhost:4200,https://flatly.ejemplo.com"
        val origins = (System.getenv("CORS_ORIGINS")?.takeIf { it.isNotBlank() } ?: env["CORS_ORIGINS"]?.takeIf { it.isNotBlank() })
            ?: "http://localhost:4200,http://localhost,capacitor://localhost"
        origins.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { origin ->
            val scheme = origin.substringBefore("://")
            allowHost(origin.substringAfter("://"), schemes = listOf(scheme))
        }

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