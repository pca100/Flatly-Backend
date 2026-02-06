package com.ProjV.routes

import com.ProjV.data.GoogleAuthUrlResponse
import com.ProjV.data.GoogleTokenResponse
import com.ProjV.data.GoogleUserInfo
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
import java.net.URLEncoder
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.client.call.body
import kotlinx.serialization.json.Json
import com.ProjV.domain.UsuariosDTO
import com.ProjV.data.Role
import java.time.LocalDateTime

fun Route.usuarioRouting(
    googleClientId: String,
    googleClientSecret: String,
    googleRedirectUri: String,
    httpClient: HttpClient
) {
    /**
     * the controler call the service
     */
    val service = UsuariosService

    /**
     * main route for users
     * route to call  http://(ip_seerver):8080/users
     */
    route("/users") {

        /**
         * any people can use
         * this get is used to view the users list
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
             * any people can register
             * route need to call is http://(ip_server):8080/users/auth/register
             */
            post("/register") {
                println("DEBUG: Recibiendo petición de registro...")
                val registerReq = call.receive<RegisterRequest>()
                val nuevoUsuario = service.register(registerReq)

                if (nuevoUsuario != null) {
                    // El !! le dice a Kotlin: "Tranquilo, sé que el ID no es nulo porque lo acabo de crear"
                    call.sessions.set(UserSession(email = nuevoUsuario.email, id = nuevoUsuario.id!!, role = nuevoUsuario.role))
                    val usuarioResponse = nuevoUsuario.copy(password_hash = "***HIDDEN***")
                    call.respond(HttpStatusCode.Created, usuarioResponse)
                } else {
                    call.respond(HttpStatusCode.Conflict, "El usuario ya existe o los datos son inválidos")
                }
            }

            /**
             * any people can log-in
             */
            post("/login") {
                val loginReq = call.receive<LoginRequest>()
                val usuario = service.login(loginReq)

                if (usuario != null) {
                    call.sessions.set(UserSession(email = usuario.email, id = usuario.id!!, role = usuario.role))
                    call.respond(HttpStatusCode.OK, "Login exitoso. Bienvenido ${usuario.name}")
                } else {
                    call.respond(HttpStatusCode.Unauthorized, "Credenciales incorrectas")
                }
            }

            /**
             * this get is for close the sesion active
             */
            get("/logout") {
                call.sessions.clear<UserSession>()
                call.respondText("Sesión cerrada correctamente.")
            }

            // ========================================
            // AUTENTICACIÓN CON GOOGLE OAUTH 2.0
            // ========================================

            /**
             * GET /users/auth/google/url
             * Genera la URL para redirigir al usuario a Google OAuth
             */
            get("/google/url") {
                try {
                    // Construir la URL de Google OAuth
                    val authUrl = buildString {
                        append("https://accounts.google.com/o/oauth2/v2/auth?")
                        append("client_id=$googleClientId")
                        append("&redirect_uri=${URLEncoder.encode(googleRedirectUri, "UTF-8")}")
                        append("&response_type=code")
                        append("&scope=${URLEncoder.encode("openid email profile", "UTF-8")}")
                        append("&access_type=offline")
                    }

                    println("✅ URL de Google generada: $authUrl")

                    // Responder con la URL
                    call.respond(
                        HttpStatusCode.OK,
                        GoogleAuthUrlResponse(authurl = authUrl)
                    )

                } catch (e: Exception) {
                    println("❌ Error generando URL: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error generando URL: ${e.message}")
                    )
                }
            }

            /**
             * GET /users/auth/google/callback
             * Google redirige aquí con el código de autorización
             */
            get("/google/callback") {
                try {
                    // 1. Obtener el código de autorización de Google
                    val code = call.request.queryParameters["code"]
                        ?: return@get call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "No se recibió el código de autorización")
                        )

                    println("📩 Código recibido de Google: ${code.take(20)}...")

                    // 2. Intercambiar el código por un access token
                    val tokenResponse = httpClient.post("https://oauth2.googleapis.com/token") {
                        header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
                        setBody(
                            listOf(
                                "code" to code,
                                "client_id" to googleClientId,
                                "client_secret" to googleClientSecret,
                                "redirect_uri" to googleRedirectUri,
                                "grant_type" to "authorization_code"
                            ).formUrlEncode()
                        )
                    }

                    if (!tokenResponse.status.isSuccess()) {
                        val errorBody = tokenResponse.bodyAsText()
                        println("❌ Error obteniendo token: ${tokenResponse.status} - $errorBody")
                        return@get call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Error obteniendo token de Google: $errorBody")
                        )
                    }

                    val tokenData = tokenResponse.body<GoogleTokenResponse>()
                    println("✅ Access token obtenido: ${tokenData.accesstoken.take(20)}...")

                    // 3. Usar el token para obtener información del usuario
                    val userInfoResponse = httpClient.get("https://www.googleapis.com/oauth2/v2/userinfo") {
                        header(HttpHeaders.Authorization, "Bearer ${tokenData.accesstoken}")
                    }

                    if (!userInfoResponse.status.isSuccess()) {
                        val errorBody = userInfoResponse.bodyAsText()
                        println("❌ Error obteniendo info de usuario: ${userInfoResponse.status} - $errorBody")
                        return@get call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Error obteniendo información del usuario")
                        )
                    }

                    val googleUser = userInfoResponse.body<GoogleUserInfo>()
                    println("✅ Usuario de Google: ${googleUser.email}")

                    // 4. Verificar si el usuario ya existe en nuestra DB
                    val usuarioExistente = service.buscarPorEmail(googleUser.email)

                    val usuario = if (usuarioExistente != null) {
                        // Usuario existente - solo actualizamos avatar si hace falta
                        println("👤 Usuario existente encontrado: ${usuarioExistente.email}")
                        usuarioExistente
                    } else {
                        // Usuario nuevo - lo creamos
                        println("➕ Creando nuevo usuario desde Google...")
                        val nuevoUsuario = UsuariosDTO(
                            id = null,
                            role = Role.STUDENT, // Por defecto son estudiantes
                            name = googleUser.name,
                            email = googleUser.email,
                            password_hash = "", // No tiene contraseña normal
                            created_at = LocalDateTime.now(),
                            phone = null,
                            avatarUrl = googleUser.picture,
                            googleid = googleUser.id
                        )

                        // Insertamos el usuario
                        val idGenerado = service.registrarUsuarioGoogle(nuevoUsuario)
                        if (idGenerado == -1L) {
                            return@get call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to "Error al crear usuario")
                            )
                        }

                        nuevoUsuario.copy(id = idGenerado)
                    }

                    // 5. Crear sesión
                    call.sessions.set(
                        UserSession(
                            email = usuario.email,
                            id = usuario.id!!,
                            role = usuario.role
                        )
                    )

                    println("✅ Sesión creada para: ${usuario.email}")

                    // 6. Redirigir al frontend (ajusta la URL según tu app)
                    call.respondRedirect("http://localhost:3000/dashboard?login=success")

                } catch (e: Exception) {
                    println("❌ Error en callback de Google: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error en autenticación con Google: ${e.message}")
                    )
                }
            }
        }

        authenticate("auth-session") {

            /**
             * search his information
             */
            route("/information") {
                get("{id}") {
                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "ID no válido")
                        return@get
                    }

                    val usuario = service.buscarPorId(id)
                    if (usuario != null) {
                        // Ocultar contraseña
                        call.respond(usuario.copy(password_hash = "***HIDDEN***"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Usuario no encontrado")
                    }
                }
            }

            /**
             * actulize de user information
             */
            route("/actualizeInfo") {
                put("{id}") {
                    val session = call.sessions.get<UserSession>()
                        ?: return@put call.respond(HttpStatusCode.Unauthorized, "No hay sesión activa")

                    try {
                        val updateReq = call.receive<ActualizarUsuarioRequest>()
                        val filas = service.actualizarUsuario(session.email, updateReq)

                        if (filas > 0) {
                            call.respond(HttpStatusCode.OK, "Información de perfil actualizada")
                        } else {
                            call.respond(HttpStatusCode.NotFound, "No se encontró el usuario")
                        }
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.BadRequest, "Error en el formato de datos")
                    }
                }
            }

            /**
             * delete the coun of user
             */
            route("/deleteUser") {
                delete("{id}") {
                    val session = call.sessions.get<UserSession>()
                        ?: return@delete call.respond(HttpStatusCode.Unauthorized, "No hay sesión activa")

                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "ID no válido")
                        return@delete
                    }

                    // Solo puede eliminar su propia cuenta (a menos que sea admin)
                    if (session.id != id) {
                        call.respond(HttpStatusCode.Forbidden, "No puedes eliminar cuentas de otros usuarios")
                        return@delete
                    }

                    val eliminado = service.borrarUsuario(id)
                    if (eliminado > 0) {
                        // Cerrar sesión después de eliminar
                        call.sessions.clear<UserSession>()
                        call.respond(HttpStatusCode.OK, "Usuario eliminado exitosamente")
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Usuario no encontrado")
                    }
                }
            }
        }
    }
}