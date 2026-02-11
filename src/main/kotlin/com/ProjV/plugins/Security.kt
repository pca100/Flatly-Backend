package com.ProjV.plugins

import com.ProjV.domain.UserSession // Importamos desde domain
import io.ktor.server.application.plugin
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.sessions.*
import io.ktor.server.response.*


fun Application.configureSecurity() {
    install(Sessions) {
        cookie<UserSession>("USER_SESSION") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 86400  // 24 horas

            // 🔒 SEGURIDAD: Protección contra XSS
            cookie.httpOnly = true

            // 🌐 DESARROLLO LOCAL (HTTP sin HTTPS)
            // Permite que Angular en localhost:4200 envíe cookies a localhost:8080
            cookie.extensions["SameSite"] = "Lax"

            /* 🚀 PRODUCCIÓN (cuando despliegues con HTTPS):
            cookie.extensions["SameSite"] = "None"
            cookie.secure = true  // Requiere HTTPS
            */
        }
    }

    install(Authentication) {
        // 1. Vía COOKIE (lo que ya tenías)
        session<UserSession>("auth-session") {
            validate { session -> session }
            challenge {
                call.respondText("401: No autorizado. Debes iniciar sesión.", status = io.ktor.http.HttpStatusCode.Unauthorized)
            }
        }

        // 2. Vía HEADER (lo que necesita tu compañero de Angular)
        bearer("auth-bearer") {
            authenticate { tokenCredential ->
                try {
                    // Usamos JSON para deserializar el token que envía Angular
                    val session = kotlinx.serialization.json.Json.decodeFromString<UserSession>(tokenCredential.token)

                    // Si el email no está vacío, es que el objeto es válido
                    if (session.email.isNotEmpty()) {
                        UserIdPrincipal(session.id.toString())
                    } else null
                } catch (e: Exception) {
                    null // Token inválido, deniega acceso
                }
            }
        }
    }
}