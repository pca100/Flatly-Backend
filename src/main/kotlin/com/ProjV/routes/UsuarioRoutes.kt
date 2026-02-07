package com.ProjV.routes

import com.ProjV.data.Role
import com.ProjV.domain.UserSession
import com.ProjV.domain.request.ActualizarUsuarioRequest
import com.ProjV.domain.request.LoginRequest
import com.ProjV.domain.request.RegisterRequest
import com.ProjV.firebase.FirebaseAuthService
import com.ProjV.firebase.FirebaseTokenRequest
import com.ProjV.plugins.*
import com.ProjV.services.UsuariosService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*

fun Route.usuarioRouting() {
    /**
     * El servicio de usuarios
     */
    val service = UsuariosService

    route("/users") {

        /**
         * GET /users
         * Ver lista de usuarios (público o admin)
         */
        get {
            try {
                val list = service.listarUsuarios()
                println("✅ DB OK: ${list.size} usuarios encontrados")
                call.respond(list.map { it.copy(password_hash = "***HIDDEN***") })
            } catch (e: Exception) {
                println("❌ ERROR: ${e.message}")
                call.respond(HttpStatusCode.InternalServerError, e.message ?: "Error desconocido")
            }
        }

        route("/auth") {
            /**
             * POST /users/auth/register
             * Registro tradicional con email y contraseña
             */
            post("/register") {
                println("📝 Recibiendo solicitud de registro tradicional...")
                val registerReq = call.receive<RegisterRequest>()
                val nuevoUsuario = service.register(registerReq)

                if (nuevoUsuario != null) {
                    // Crear sesión automáticamente después del registro
                    call.sessions.set(
                        UserSession(
                            email = nuevoUsuario.email,
                            id = nuevoUsuario.id!!,
                            role = nuevoUsuario.role
                        )
                    )
                    val usuarioResponse = nuevoUsuario.copy(password_hash = "***HIDDEN***")
                    call.respond(
                        HttpStatusCode.Created,
                        mapOf(
                            "message" to "Usuario registrado exitosamente",
                            "user" to usuarioResponse
                        )
                    )
                } else {
                    call.respond(
                        HttpStatusCode.Conflict,
                        mapOf("error" to "El usuario ya existe o los datos son inválidos")
                    )
                }
            }

            /**
             * POST /users/auth/login
             * Login tradicional con email y contraseña
             */
            post("/login") {
                println("🔐 Recibiendo solicitud de login tradicional...")
                val loginReq = call.receive<LoginRequest>()
                val usuario = service.login(loginReq)

                if (usuario != null) {
                    // Crear sesión
                    call.sessions.set(
                        UserSession(
                            email = usuario.email,
                            id = usuario.id!!,
                            role = usuario.role
                        )
                    )
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "message" to "Login exitoso",
                            "user" to usuario.copy(password_hash = "***HIDDEN***")
                        )
                    )
                } else {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        mapOf("error" to "Credenciales incorrectas")
                    )
                }
            }

            /**
             * POST /users/auth/firebase
             * Login con Firebase (Google, Facebook, etc.)
             * COMPLEMENTA el login tradicional, no lo reemplaza
             */
            post("/firebase") {
                try {
                    println("🔥 Recibiendo solicitud de autenticación con Firebase...")
                    val request = call.receive<FirebaseTokenRequest>()

                    // 1. Verificar el token con Firebase
                    val verification = FirebaseAuthService.verifyIdToken(request.idToken)

                    if (!verification.valid || verification.user == null) {
                        return@post call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to (verification.error ?: "Token inválido"))
                        )
                    }

                    val firebaseUser = verification.user

                    // 2. Buscar si el usuario ya existe en nuestra base de datos
                    var usuario = service.buscarPorEmail(firebaseUser.email)

                    if (usuario == null) {
                        // Usuario nuevo desde Firebase - crear en nuestra BD
                        println("➕ Creando nuevo usuario desde Firebase: ${firebaseUser.email}")

                        val registerReq = RegisterRequest(
                            email = firebaseUser.email,
                            password = "", // Sin contraseña local porque Firebase maneja la autenticación
                            name = firebaseUser.name ?: firebaseUser.email.substringBefore("@")
                        )

                        usuario = service.register(registerReq)

                        if (usuario == null) {
                            return@post call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to "Error al crear usuario")
                            )
                        }
                    } else {
                        println("✅ Usuario existente de Firebase: ${firebaseUser.email}")
                    }

                    // 3. Crear sesión (igual que en login tradicional)
                    call.sessions.set(
                        UserSession(
                            email = usuario.email,
                            id = usuario.id!!,
                            role = usuario.role
                        )
                    )

                    println("✅ Sesión creada para usuario de Firebase: ${usuario.email}")

                    // 4. Responder con datos del usuario
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "message" to "Autenticación con Firebase exitosa",
                            "user" to usuario.copy(password_hash = "***HIDDEN***")
                        )
                    )

                } catch (e: Exception) {
                    println("❌ Error en autenticación Firebase: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error de autenticación: ${e.message}")
                    )
                }
            }

            /**
             * GET /users/auth/logout
             * Cerrar sesión (funciona para ambos tipos de login)
             */
            get("/logout") {
                call.sessions.clear<UserSession>()
                call.respond(
                    HttpStatusCode.OK,
                    mapOf("message" to "Sesión cerrada exitosamente")
                )
            }

            /**
             * GET /users/auth/session
             * Verificar si hay sesión activa
             */
            get("/session") {
                val session = call.getCurrentSession()
                if (session != null) {
                    val usuario = service.buscarPorId(session.id!!)
                    if (usuario != null) {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf(
                                "active" to true,
                                "user" to usuario.copy(password_hash = "***HIDDEN***")
                            )
                        )
                    } else {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf("active" to false)
                        )
                    }
                } else {
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("active" to false)
                    )
                }
            }
        }

        // ========================================
        // RUTAS AUTENTICADAS (requieren login)
        // ========================================
        authenticate("auth-session") {

            /**
             * GET /users/me
             * Obtener información del usuario actual
             * FUNCIONA CON AMBOS TIPOS DE LOGIN
             */
            get("/me") {
                val userId = call.requireUserId() ?: return@get

                val usuario = service.buscarPorId(userId)

                if (usuario != null) {
                    call.respond(usuario.copy(password_hash = "***HIDDEN***"))
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        mapOf("error" to "Usuario no encontrado")
                    )
                }
            }

            /**
             * PUT /users/me
             * Actualizar perfil del usuario actual
             * FUNCIONA CON AMBOS TIPOS DE LOGIN
             */
            put("/me") {
                val session = call.requireSession() ?: return@put

                try {
                    val updateReq = call.receive<ActualizarUsuarioRequest>()
                    val filas = service.actualizarUsuario(session.email, updateReq)

                    if (filas > 0) {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf("message" to "Perfil actualizado correctamente")
                        )
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Usuario no encontrado")
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error en el formato de los datos")
                    )
                }
            }

            /**
             * DELETE /users/me
             * Eliminar cuenta del usuario actual
             * FUNCIONA CON AMBOS TIPOS DE LOGIN
             */
            delete("/me") {
                val userId = call.requireUserId() ?: return@delete

                val eliminado = service.borrarUsuario(userId)

                if (eliminado > 0) {
                    // Cerrar sesión después de eliminar
                    call.sessions.clear<UserSession>()
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Usuario eliminado correctamente")
                    )
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        mapOf("error" to "Usuario no encontrado")
                    )
                }
            }

            /**
             * GET /users/me/favorites
             * Obtener favoritos del usuario actual
             */
            get("/me/favorites") {
                val userId = call.requireUserId() ?: return@get

                try {
                    val favorites = com.ProjV.services.FavoritosService.getUserFavorites(userId)
                    call.respond(HttpStatusCode.OK, favorites)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener favoritos")
                    )
                }
            }

            /**
             * POST /users/me/favorites/{propertyId}
             * Añadir propiedad a favoritos
             */
            post("/me/favorites/{propertyId}") {
                val userId = call.requireUserId() ?: return@post
                val propertyId = call.parameters["propertyId"]?.toLongOrNull()
                    ?: return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de propiedad inválido")
                    )

                try {
                    com.ProjV.services.FavoritosService.addFavorite(userId, propertyId)
                    call.respond(
                        HttpStatusCode.Created,
                        mapOf("message" to "Añadido a favoritos")
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al añadir favorito")
                    )
                }
            }

            /**
             * DELETE /users/me/favorites/{propertyId}
             * Eliminar de favoritos
             */
            delete("/me/favorites/{propertyId}") {
                val userId = call.requireUserId() ?: return@delete
                val propertyId = call.parameters["propertyId"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de propiedad inválido")
                    )

                try {
                    com.ProjV.services.FavoritosService.removeFavorite(userId, propertyId)
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Eliminado de favoritos")
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al eliminar favorito")
                    )
                }
            }

            /**
             * GET /users/{id}
             * Ver información de otro usuario (búsqueda por ID)
             */
            get("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                    return@get
                }

                val usuario = service.buscarPorId(id)
                if (usuario != null) {
                    call.respond(usuario.copy(password_hash = "***HIDDEN***"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
                }
            }
        }
    }
}