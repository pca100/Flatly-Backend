package com.ProjV.plugins

import com.ProjV.data.Role
import com.ProjV.domain.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*

/**
 * Extension para validar roles en una ruta.
 * Uso más simple y directo sin el plugin complejo.
 */
suspend fun ApplicationCall.requireRole(vararg allowedRoles: Role): UserSession? {
    val session = sessions.get<UserSession>()

    // Si no hay sesión, rechazar
    if (session == null) {
        respond(
            HttpStatusCode.Unauthorized,
            mapOf("error" to "No hay sesión activa. Debes iniciar sesión.")
        )
        return null
    }

    // Si el usuario no tiene ninguno de los roles permitidos
    if (session.role !in allowedRoles) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf(
                "error" to "No tienes permisos suficientes para acceder a este recurso",
                "required_roles" to allowedRoles.map { it.name },
                "your_role" to session.role.name
            )
        )
        return null
    }

    // Todo OK, devolver la sesión
    return session
}

/**
 * Extension para validar un rol específico.
 * Devuelve la sesión si el usuario tiene el rol correcto, null en caso contrario.
 */
suspend fun ApplicationCall.requireStudentRole(): UserSession? {
    return requireRole(Role.STUDENT)
}

suspend fun ApplicationCall.requireOwnerRole(): UserSession? {
    return requireRole(Role.OWNER)
}

suspend fun ApplicationCall.requireAdminRole(): UserSession? {
    return requireRole(Role.ADMIN)
}