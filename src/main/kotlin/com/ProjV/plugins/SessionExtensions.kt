package com.ProjV.plugins

import com.ProjV.domain.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*

fun ApplicationCall.getCurrentSession(): UserSession? {
    return principal<UserSession>()
}

suspend fun ApplicationCall.requireSession(): UserSession? {
    val session = getCurrentSession()
    if (session == null) {
        respond(
            HttpStatusCode.Unauthorized,
            mapOf("error" to "No hay sesión activa. Debes iniciar sesión.")
        )
    }
    return session
}

fun ApplicationCall.getCurrentUserId(): Long? {
    return getCurrentSession()?.id
}

suspend fun ApplicationCall.requireUserId(): Long? {
    val session = requireSession() ?: return null
    val userId = session.id

    if (userId == null) {
        respond(
            HttpStatusCode.InternalServerError,
            mapOf("error" to "Error en la sesión: ID de usuario no disponible")
        )
        return null
    }

    return userId
}

suspend fun ApplicationCall.requireOwnership(resourceOwnerId: Long): Boolean {
    val userId = requireUserId() ?: return false
    if (userId != resourceOwnerId) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf("error" to "No tienes permisos para acceder a este recurso")
        )
        return false
    }
    return true
}