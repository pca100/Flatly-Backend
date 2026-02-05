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
                    call.sessions.set(UserSession(email = nuevoUsuario.email, id = nuevoUsuario.id!!))
                    call.respond(HttpStatusCode.Created, nuevoUsuario)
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
                    call.sessions.set(UserSession(email = usuario.email, id = usuario.id!!))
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
                        call.respond(usuario)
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
                    val id = call.parameters["id"]?.toLongOrNull()
                    if (id == null) {
                        call.respond(HttpStatusCode.BadRequest, "ID no válido")
                        return@delete
                    }

                    val eliminado = service.borrarUsuario(id)
                    if (eliminado > 0) {
                        call.respond(HttpStatusCode.OK, "Usuario eliminado")
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Usuario no encontrado")
                    }
                }
            }
        }
    }

    // --- AQUÍ ESTÁ TU DOCUMENTACIÓN DE RUTAS FUTURAS ---

    route("/students") {
        // solicitud de unirse a un hogar
        // pagar facturas
        // añadir importe a las
    }

    route("/OWNER") {
        // poner en alquiler un hogar
        // alquilar una casa ( aceptar solicitud de entrar en hogar )
    }

    route("/admin") {
        // ver todos los usuarios
        // eliminar cualquier usuario
        // cambiar roll de usuarios
        // eliminar propiedad
        // cambiar propiedad de dueño
    }
}