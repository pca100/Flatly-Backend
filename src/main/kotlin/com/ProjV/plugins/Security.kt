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
            cookie.maxAgeInSeconds = 86400
            cookie.secure = false      // Obligatorio: false para HTTP
            cookie.httpOnly = true     // Recomendado: seguridad contra XSS

            // CAMBIO CLAVE: Usa "Lax" en lugar de "none".
            // "none" solo funciona si secure = true (requiere HTTPS).
            cookie.extensions["SameSite"] = "Lax"
        }
    }

    install(Authentication) {
        // Asegúrate de que tus rutas usen este nombre exacto: "auth-session"
        session<UserSession>("auth-session") {
            validate { session -> session }
            challenge {
                call.respondText("401: No autorizado", status = io.ktor.http.HttpStatusCode.Unauthorized)
            }
        }


        // 2. Vía HEADER (lo que necesita tu compañero de Angular)
        bearer("auth-bearer") {
            authenticate { tokenCredential ->
                try {
                    // Decodificar Base64 → JSON → UserSession
                    val json = String(java.util.Base64.getDecoder().decode(tokenCredential.token))
                    val session = kotlinx.serialization.json.Json.decodeFromString<UserSession>(json)

                    if (session.email.isNotEmpty()) {
                        session
                    } else null
                } catch (e: Exception) {
                    null
                }
            }
        }
    }
}