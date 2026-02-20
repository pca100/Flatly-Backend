package com.ProjV.plugins

import com.ProjV.domain.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*

/**
 * Obtiene la sesión actual del contexto de autenticación.
 */
fun ApplicationCall.getCurrentSession(): UserSession? {
    // Usamos .authentication para evitar el aviso de "tachado"
    return this.authentication.principal<UserSession>()
}

/**
 * Obliga a que exista una sesión; si no, responde con 401.
 */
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

/**
 * Obtiene el ID del usuario o lanza un error de servidor si falta.
 */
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

/**
 * Verifica si el usuario actual es el dueño de un recurso.
 */
suspend fun ApplicationCall.requireOwnership(resourceOwnerId: Long): Boolean {
    val userId = requireUserId() ?: return false
    if (userId != resourceOwnerId) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf("error" to "No tienes permiso para acceder a este recurso")
        )
        return false
    }
    return true
}