package com.ProjV.routes

import com.ProjV.data.GoogleAuthUrlResponse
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

lateinit var googleClientId: String
lateinit var googleClientSecret: String
lateinit var googleRedirectUri: String

fun Route.usuarioRouting() {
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






 get("/google/url") {
   try {
     // Construir la URL de Google OAuth
     val authUrl = buildString {
       append("https://accounts.google.com/o/oauth2/v2/auth?")
       append("clientid=$googleClientId")
       append("&redirecturi=${URLEncoder.encode(googleRedirectUri, "UTF-8")}")
       append("&responsetype=code")
       append("&scope=${URLEncoder.encode("openid email profile", "UTF-8")}")
       append("&accesstype=offline")
     }

     // Responder con la URL
     call.respond(
       HttpStatusCode.OK,
         GoogleAuthUrlResponse(authurl = authUrl)
     )

   } catch (e: Exception) {
     call.respond(
       HttpStatusCode.InternalServerError,
       mapOf("error" to "Error generando URL: ${e.message}")
     )
   }
 }


}
