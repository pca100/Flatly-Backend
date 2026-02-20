package com.ProjV.plugins

import com.ProjV.data.Role
import com.ProjV.domain.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*

/**
 * Valida si el usuario tiene los roles permitidos consultando la sesión.
 */
suspend fun ApplicationCall.requireRole(vararg allowedRoles: Role): UserSession? {
    // Cambiado a authentication.principal para Ktor 3.x
    val session = this.authentication.principal<UserSession>()

    if (session == null) {
        respond(
            HttpStatusCode.Unauthorized,
            mapOf("error" to "No hay sesión activa. Debes iniciar sesión.")
        )
        return null
    }

    if (session.role !in allowedRoles) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf(
                "error" to "No tienes permisos suficientes",
                "required_roles" to allowedRoles.map { it.name },
                "your_role" to session.role.name
            )
        )
        return null
    }

    return session
}

// Atajos útiles para tus rutas
suspend fun ApplicationCall.requireStudentRole(): UserSession? = requireRole(Role.STUDENT)
suspend fun ApplicationCall.requireOwnerRole(): UserSession? = requireRole(Role.OWNER)
suspend fun ApplicationCall.requireAdminRole(): UserSession? = requireRole(Role.ADMIN)