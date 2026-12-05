package com.ProjV.plugins

import com.ProjV.domain.UserSession
import io.github.cdimascio.dotenv.dotenv
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.sessions.*

private val env = dotenv { ignoreIfMissing = true }

fun Application.configureSecurity() {
    // Clave HMAC para firmar la cookie: sin firma, cualquiera podría editar su rol en la cookie.
    val signKey = (System.getenv("SESSION_SIGN_KEY") ?: env["SESSION_SIGN_KEY"])
        ?.takeIf { it.length >= 32 }
        ?: error("SESSION_SIGN_KEY no configurada (mínimo 32 caracteres)")
    val secureCookie = (System.getenv("COOKIE_SECURE") ?: env["COOKIE_SECURE"]) == "true"

    install(Sessions) {
        cookie<UserSession>("USER_SESSION") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 86400
            cookie.secure = secureCookie // true en producción (HTTPS)
            cookie.httpOnly = true
            cookie.extensions["SameSite"] = "Lax"
            transform(SessionTransportTransformerMessageAuthentication(signKey.toByteArray()))
        }
    }

    install(Authentication) {
        session<UserSession>("auth-session") {
            validate { session -> session.takeIf { it.email.isNotEmpty() } }
        }
    }
}
