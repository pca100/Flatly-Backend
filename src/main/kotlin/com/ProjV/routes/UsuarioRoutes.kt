package com.ProjV.routes

import com.ProjV.domain.request.RegisterRequest
import com.ProjV.domain.request.LoginRequest
import com.ProjV.services.UsuariosService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import com.ProjV.domain.UserSession
import com.ProjV.domain.request.ActualizarUsuarioRequest
import io.ktor.server.auth.authenticate

fun Route.usuarioRouting() {
    /**
     * The controller calls the service
     */
    val service = UsuariosService

    /**
     * Main route for users
     * Call: http://(server_ip):8080/users
     */
    route("/users") {

        /**
         * Anyone can use
         * This GET is used to view the user list
         */
        get {
            try {
                val list = service.listarUsuarios()
                println("DB OK: ${list.size} usuarios encontrados")
                call.respond(list)
            } catch (e: Exception) {
                println("ERROR: ${e.message}")
                call.respond(HttpStatusCode.InternalServerError, e.message ?: "Error desconocido")
            }
        }

        route("/auth") {
            /**
             * Anyone can register
             * Route: http://(server_ip):8080/users/auth/register
             */
            post("/register") {
                println("DEBUG: Receiving registration request...")
                val registerReq = call.receive<RegisterRequest>()
                val nuevoUsuario = service.register(registerReq)

                if (nuevoUsuario != null) {
                    call.sessions.set(UserSession(email = nuevoUsuario.email, id = nuevoUsuario.id!!, role = nuevoUsuario.role))
                    val usuarioResponse = nuevoUsuario.copy(password_hash = "***HIDDEN***")
                    call.respond(HttpStatusCode.Created, usuarioResponse)
                } else {
                    call.respond(HttpStatusCode.Conflict, "User already exists or invalid data")
                }
            }

            /**
             * Anyone can login
             */
            post("/login") {
                val loginReq = call.receive<LoginRequest>()
                val usuario = service.login(loginReq)

                if (usuario != null) {
                    call.sessions.set(UserSession(email = usuario.email, id = usuario.id!!, role = usuario.role))
                    call.respond(HttpStatusCode.OK, "Login successful. Welcome ${usuario.name}")
                } else {
                    call.respond(HttpStatusCode.Unauthorized, "Incorrect credentials")
                }
            }

            /**
             * This GET is to close the active session
             */
            get("/logout") {
                call.sessions.clear<UserSession>()
                call.respondText("Session closed successfully.")
            }

            /**
             * POST /users/auth/firebase
             * Autenticación mediante Firebase
             * El frontend envía el email del usuario autenticado por Firebase
             */
            post("/firebase") {
                try {
                    // Receive user data from Firebase
                    val firebaseReq = call.receive<FirebaseAuthRequest>()

                    // Check if user already exists
                    var usuario = service.buscarPorEmail(firebaseReq.email)

                    if (usuario == null) {
                        // New user - create in our database
                        println("➕ Creating new user from Firebase: ${firebaseReq.email}")

                        val registerReq = RegisterRequest(
                            email = firebaseReq.email,
                            password = "", // No password needed because Firebase handles authentication
                            name = firebaseReq.name ?: firebaseReq.email.substringBefore("@")
                        )

                        usuario = service.register(registerReq)

                        if (usuario == null) {
                            return@post call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to "Error creating user")
                            )
                        }
                    }

                    // Create session
                    call.sessions.set(
                        UserSession(
                            email = usuario.email,
                            id = usuario.id!!,
                            role = usuario.role
                        )
                    )

                    println("✅ Session created for Firebase user: ${usuario.email}")

                    // Respond with user data (without password)
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "message" to "Authentication successful",
                            "user" to usuario.copy(password_hash = "***HIDDEN***")
                        )
                    )

                } catch (e: Exception) {
                    println("❌ Error in Firebase authentication: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Authentication error: ${e.message}")
                    )
                }
            }
        }

        authenticate("auth-session") {

            /**
             * Search user information
             */
            route("/information") {
                get("{id}") {
                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                        return@get
                    }

                    val usuario = service.buscarPorId(id)
                    if (usuario != null) {
                        // Hide password
                        call.respond(usuario.copy(password_hash = "***HIDDEN***"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                    }
                }
            }

            /**
             * Update user information
             */
            route("/actualizeInfo") {
                put("{id}") {
                    val session = call.sessions.get<UserSession>()
                        ?: return@put call.respond(HttpStatusCode.Unauthorized, "No active session")

                    try {
                        val updateReq = call.receive<ActualizarUsuarioRequest>()
                        val filas = service.actualizarUsuario(session.email, updateReq)

                        if (filas > 0) {
                            call.respond(HttpStatusCode.OK, "Profile information updated")
                        } else {
                            call.respond(HttpStatusCode.NotFound, "User not found")
                        }
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.BadRequest, "Data format error")
                    }
                }
            }

            /**
             * Delete user account
             */
            route("/deleteUser") {
                delete("{id}") {
                    val session = call.sessions.get<UserSession>()
                        ?: return@delete call.respond(HttpStatusCode.Unauthorized, "No active session")

                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                        return@delete
                    }

                    // Can only delete own account (unless admin)
                    if (session.id != id) {
                        call.respond(HttpStatusCode.Forbidden, "Cannot delete other users' accounts")
                        return@delete
                    }

                    val eliminado = service.borrarUsuario(id)
                    if (eliminado > 0) {
                        // Close session after deletion
                        call.sessions.clear<UserSession>()
                        call.respond(HttpStatusCode.OK, "User deleted successfully")
                    } else {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                    }
                }
            }
        }
    }
}

/**
 * Model for Firebase authentication
 */
@kotlinx.serialization.Serializable
data class FirebaseAuthRequest(
    val email: String,
    val name: String? = null,
    val photoUrl: String? = null
)