package com.ProjV.routes

import com.ProjV.com.ProjV.domain.request.RegisterRequest
import com.ProjV.data.Role
import com.ProjV.domain.request.LoginRequest
import com.ProjV.services.UsuariosService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import com.ProjV.domain.UserSession
import com.ProjV.domain.UsuariosDTO
import com.ProjV.domain.request.ActualizarUsuarioRequest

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

        routing {
            get("/") {
                call.respondText("Servidor Flatly funcionando en Docker!")
            }
            usuarioRouting() // Aquí es donde cargan tus rutas de /users
        }

        /**
         * any people can use
         * this get is used to view the users list
         */
        get{
            val list = service.listarUsuarios()
            call.respond(list)
        }


        route ("/auth"){
            /**
            * any people can register
            * route need to call is http://(ip_server):8080/users/auth/register
            */
            route("/register"){

                /*
                 for register a new user need post : email, password, name;
                 ejemple.json:
                 {
                 "email" : "ejemple@gmail.com"
                 "password" : "1234"
                 "name" : "ejemple"
                 }
                 */
                post {
                    val registerReq = call.receive<RegisterRequest>()

                    /**
                     * this function is used to verific the user is register correctly
                     */
                    val nuevoUsuario = UsuariosService.register(registerReq)

                    /**
                     * verifique the user is created correctly
                     */
                    if (nuevoUsuario != null) {

                        /**
                         * if the user is registerCorrectly inicilaice sesion with the information of register
                         * si el usuario se ha registrado correctamente se iniciara seion con los datos del regristo
                         */
                        call.sessions.set(UserSession(email = nuevoUsuario.email))

                        call.respond(

                            HttpStatusCode.Created,

                            /**
                             * mensage to console for registe correctly
                             */
                            "Usuario registrado e inicio de sesión automático: Bienvenido ${nuevoUsuario.name}"
                        )
                    } else {

                        /**
                         * mesage to console if the register fail
                         */
                        call.respond(HttpStatusCode.Conflict, "El usuario ya existe o los datos son inválidos")
                    }
                }
            }


            /**
             * any people can log-in
             * this post is used to initialize sesion whit user registed in database
             * route need to call is http://(ip_server):8080/users/auth/login
             */
            post("/login") {
                val loginReq = call.receive<LoginRequest>()
                /*
                ejemple json:
                {
                 "email" : "ejemple@gmail.com"
                 "password" : "1234"
                }
                 */

                /**
                 * call to the logic of log-in service
                 */
                val usuario = service.login(loginReq)

                /**
                 * verifique the user exist
                 */
                if (usuario != null) {
                    call.sessions.set(UserSession(email = usuario.email))

                    /**
                     * mesage to console to log-in sucesfull
                     */
                    call.respond(HttpStatusCode.OK, "Login exitoso. Bienvenido ${usuario.name}")
                } else {

                    /**
                     * mesage to console to incorrect credentials
                     */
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

        /**
         * any registed user can use
         * search his information
         */
        route ("/information"){

            get("{id}") {

                val id = call.parameters["id"]?.toLongOrNull()
                    ?: return@get call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val usuario = service.buscarPorId(id)

                if (usuario != null) {
                    call.respond(usuario)
                } else {
                    call.respondText("Usuario no encontrado", status = HttpStatusCode.NotFound)
                }
            }
        }

        /**
         * any register user can use
         * actulize de user information
         */
        route ("/actualizeInfo"){

            route("/actualizeInfo") {
                put {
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
        }

        /**
         * any register user can use
         * delete the coun of user
         */
        route ("/deleteUser"){

            delete("{id}") {

                val id = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val eliminado = service.borrarUsuario(id)
                if (eliminado > 0) {
                    call.respondText("Usuario eliminado", status = HttpStatusCode.OK)
                } else {
                    call.respondText("Usuario no encontrado", status = HttpStatusCode.NotFound)
                }
            }
        }
    }
}
