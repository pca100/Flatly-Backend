package com.ProjV.routes

import com.ProjV.data.Role
import com.ProjV.data.UsersDAO
import com.ProjV.plugins.requireSession
import com.ProjV.domain.UserSession
import com.ProjV.domain.UsersDTO
import com.ProjV.domain.request.UpdateUserRequest
import com.ProjV.domain.request.LoginRequest
import com.ProjV.domain.request.RegisterRequest
import com.ProjV.firebase.FirebaseAuthService
import com.ProjV.firebase.FirebaseTokenRequest
import com.ProjV.plugins.getCurrentSession
import com.ProjV.services.FavoritesService
import com.ProjV.services.UsersService
import io.ktor.http.*
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import kotlinx.serialization.Serializable

fun Route.usuarioRouting() {
    val service = UsersService

    route("/users") {

        /**
         * GET /users
         * Retrieve a list of all users.
         * Public access (or restrict as needed).
         */
        get {
            try {
                val list = service.listarUsuarios()
                // Convert list to safe response list
                call.respond(list.map { it.toResponse() })
            } catch (e: Exception) {
                call.application.environment.log.error("Error listing users", e)
                call.respond(HttpStatusCode.InternalServerError, "Error interno del servidor")
            }
        }

        // ========================================
        // AUTHENTICATION ROUTES (No session required)
        // ========================================
        route("/auth") {

            /**
             * POST /users/auth/register
             * Traditional registration with email and password.
             * Returns: AuthResponse (message + user)
             */
            post("/register") {
                val registerReq = call.receive<RegisterRequest>()
                val nuevoUsuario = service.register(registerReq)

                if (nuevoUsuario != null) {
                    call.sessions.set(nuevoUsuario.toUserSession())
                    call.respond(
                        HttpStatusCode.Created,
                        AuthResponse(
                            message = "Usuario registrado exitosamente",
                            user = nuevoUsuario.toResponse()
                        )
                    )
                } else {
                    call.respond(HttpStatusCode.Conflict, "El usuario ya existe o datos inválidos")
                }
            }

            /**
             * POST /users/auth/login
             * Traditional login with email and password.
             * Returns: AuthResponse (message + user)
             */
            post("/login") {
                val loginReq = call.receive<LoginRequest>()
                val user = service.login(loginReq)

                if (user != null) {
                    call.sessions.set(user.toUserSession())
                    call.respond(
                        HttpStatusCode.OK,
                        AuthResponse(
                            message = "Login exitoso",
                            user = user.toResponse()
                        )
                    )
                } else {
                    call.respond(HttpStatusCode.Unauthorized, "Credenciales incorrectas")
                }
            }

            /**
             * POST /users/auth/firebase
             * Login/Register using Firebase Token (Google, Facebook, etc).
             * Automatically registers the user if they don't exist locally.
             */
            post("/firebase") {
                try {
                    val request = call.receive<FirebaseTokenRequest>()
                    val verification = FirebaseAuthService.verifyIdToken(request.idToken)

                    if (!verification.valid || verification.user == null) {
                        return@post call.respond(HttpStatusCode.Unauthorized, "Token inválido")
                    }

                    val firebaseUser = verification.user
                    var usuario = service.buscarPorEmail(firebaseUser.email)

                    // Register if user doesn't exist
                    if (usuario == null) {
                        val registerReq = RegisterRequest(
                            email = firebaseUser.email,
                            password = "", // Managed by Firebase
                            name = firebaseUser.name ?: firebaseUser.email.substringBefore("@")
                        )
                        usuario = service.register(registerReq)
                    }

                    if (usuario != null) {
                        call.sessions.set(usuario.toUserSession())
                        call.respond(
                            HttpStatusCode.OK,
                            AuthResponse(
                                message = "Autenticación Firebase exitosa",
                                user = usuario.toResponse()
                            )
                        )
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, "Error al procesar usuario")
                    }

                } catch (e: Exception) {
                    call.application.environment.log.error("Firebase Auth Error", e)
                    call.respond(HttpStatusCode.InternalServerError, "Error de autenticación")
                }
            }
        }

        // ========================================
        // PROTECTED ROUTES (Require 'auth-session')
        // ========================================
        authenticate( "auth-session") {
            /**
             * GET /users/session
             * Check if the current session is active.
             * Useful for frontend app initialization.
             */
            get("/session") {
                try {
                    val session = call.getCurrentSession()

                    if (session != null) {
                        val usuario = service.buscarPorId(session.id ?: -1)
                        if (usuario != null) {
                            // CAMBIO AQUÍ: Usamos SessionResponse en lugar de mapOf
                            call.respond(
                                HttpStatusCode.OK,
                                SessionResponse(
                                    active = true,
                                    user = usuario.toResponse()
                                )
                            )
                            return@get
                        }
                    }

                    // Respuesta cuando no hay sesión
                    call.respond(HttpStatusCode.OK, SessionResponse(active = false))

                } catch (e: Exception) {
                    call.application.environment.log.error("Error en /session", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error interno de serialización"))
                }
            }

            /**
             * POST /users/logout
             * Clears the current session.
             */
            post("/logout") {
                call.sessions.clear<UserSession>()
                call.respond(HttpStatusCode.OK, mapOf("message" to "Sesión cerrada"))
            }

            /**
             * GET /users/me
             * Get current logged-in user details.
             */
            get("/me") {
                val user = call.principal<UserSession>()
                if (user == null) {
                    call.respondText("El servidor tiene la cookie pero no reconoce al usuario", status = HttpStatusCode.Unauthorized)
                } else {
                    call.respond(user)
                }
            }

            /**
             * PUT /users/me
             * Update current user profile.
             */
            put("/me") {
                val session = call.requireSession() ?: return@put
                try {
                    val updateReq = call.receive<UpdateUserRequest>()
                    val filas = service.actualizarUsuario(session.email, updateReq)

                    if (filas > 0) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Perfil actualizado"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, "No se pudo actualizar")
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Datos inválidos")
                }
            }

            /**
             * DELETE /users/me
             * Delete current user account.
             */
            delete("/me") {
                val session = call.requireSession() ?: return@delete
                val eliminado = service.borrarUsuario(session.id!!)

                if (eliminado > 0) {
                    call.sessions.clear<UserSession>()
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Cuenta eliminada"))
                } else {
                    call.respond(HttpStatusCode.NotFound, "Error al eliminar")
                }
            }

            /**
             * GET /users/me/favorites
             * Get list of favorite properties.
             */
            get("/me/favorites") {
                val session = call.requireSession() ?: return@get
                try {
                    val favorites = FavoritesService.getUserFavorites(session.id!!)
                    call.respond(HttpStatusCode.OK, favorites)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, "Error al obtener favoritos")
                }
            }

            /**
             * POST /users/me/favorites/{propertyId}
             * Add a property to favorites.
             */
            post("/me/favorites/{propertyId}") {
                val session = call.requireSession() ?: return@post
                val propertyId = call.parameters["propertyId"]?.toLongOrNull()

                if (propertyId != null) {
                    FavoritesService.addFavorite(session.id!!, propertyId)
                    call.respond(HttpStatusCode.Created, mapOf("message" to "Añadido a favoritos"))
                } else {
                    call.respond(HttpStatusCode.BadRequest, "ID inválido")
                }
            }

            /**
             * DELETE /users/me/favorites/{propertyId}
             * Remove a property from favorites.
             */
            delete("/me/favorites/{propertyId}") {
                val session = call.requireSession() ?: return@delete
                val propertyId = call.parameters["propertyId"]?.toLongOrNull()

                if (propertyId != null) {
                    FavoritesService.removeFavorite(session.id!!, propertyId)
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Eliminado de favoritos"))
                } else {
                    call.respond(HttpStatusCode.BadRequest, "ID inválido")
                }
            }

            /**
             * PUT /users/me/become-owner
             * Cambia el rol del usuario autenticado de STUDENT a OWNER.
             */
            put("/me/becomeOwner") {
                val session = call.requireSession() ?: return@put

                if (session.role != Role.STUDENT) {
                    call.respond(
                        HttpStatusCode.Conflict,
                        mapOf("error" to "Solo los estudiantes pueden convertirse en propietarios")
                    )
                    return@put
                }

                val updated = UsersDAO.updateRole(session.id!!, Role.OWNER)

                if (updated) {
                    // Actualizar la cookie con el nuevo rol
                    call.sessions.set(session.copy(role = Role.OWNER))
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Ahora eres propietario"))
                } else {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "No se pudo actualizar el rol"))
                }
            }
            /**
             * PUT /users/me/return-student
             * Cambia el rol del usuario autenticado de OWNER a STUDENT.
             */
            put("/me/returnStudent") {
                val session = call.requireSession() ?: return@put

                if (session.role != Role.OWNER) {
                    call.respond(
                        HttpStatusCode.Conflict,
                        mapOf("error" to "Solo los propietarios pueden volver a ser estudiantes")
                    )
                    return@put
                }

                val updated = UsersDAO.updateRole(session.id!!, Role.STUDENT)

                if (updated) {
                    call.sessions.set(session.copy(role = Role.STUDENT))
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Ahora eres estudiante"))
                } else {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "No se pudo actualizar el rol"))
                }
            }

            @Serializable
            data class AdminRequest(val adminPass: String)

            fun Route.adminConversionRoute() {

                // Ruta: PUT /users/me/becomeAdmin
                put("/me/becomeAdmin") {
                    // 2. Obtenemos la sesión actual
                    val session = call.requireSession() ?: return@put

                    // 3. Intentamos recibir el JSON
                    val request = try {
                        call.receive<AdminRequest>()
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Cuerpo JSON inválido o falta 'adminPass'"))
                        return@put
                    }

                    // 4. Verificamos la contraseña "Root"
                    if (request.adminPass != "Root") {
                        call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Contraseña de administrador incorrecta"))
                        return@put
                    }

                    // 5. Actualizamos en la DB
                    val updated = UsersDAO.updateRole(session.id!!, Role.ADMIN)

                    if (updated) {
                        val newSession = session.copy(role = Role.ADMIN)

                        // 6. Actualizamos sesión y principal para que el cambio sea instantáneo
                        call.sessions.set(newSession)
                        call.authentication.principal(newSession)

                        call.respond(HttpStatusCode.OK, mapOf("message" to "Ahora eres ADMINISTRADOR"))
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "No se pudo actualizar el rol"))
                    }
                }
            }
        }
    }
}

// ========================================
// EXTENSION FUNCTIONS & DTOs (The Fix)
// ========================================

/**
 * Extension to get session safely or respond Unauthorized
 */

private fun UsersDTO.toUserSession(): UserSession {
    return UserSession(email = this.email, id = this.id, role = this.role)
}

/**
 * Converts internal DTO to Safe Response DTO.
 * Converts LocalDateTime to String to prevent 500 Serialization Error.
 */
private fun UsersDTO.toResponse(): UserResponse {
    return UserResponse(
        id = this.id ?: 0,
        name = this.name,
        email = this.email,
        role = this.role.toString(),
        phone = this.phone ?: "",
        avatarUrl = this.avatarUrl ?: "",
        createdAt = this.created_at.toString()  // Critical Fix: Date to String
    )
}

/**
 * Safe Response DTO for User Data.
 * Strictly typed to ensure correct serialization.
 */
@Serializable
data class UserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val phone: String,
    val avatarUrl: String,
    val createdAt: String
)

/**
 * Structured Response for Auth actions.
 * Avoids mapOf<String, Any> issues.
 */
@Serializable
data class AuthResponse(
    val message: String,
    val user: UserResponse
)

@Serializable
data class SessionResponse(
    val active: Boolean,
    val user: UserResponse? = null
)