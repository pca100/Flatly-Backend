package com.ProjV.routes

import com.ProjV.com.ProjV.domain.request.RegisterRequest
import com.ProjV.domain.request.LoginRequest
import com.ProjV.services.UsuariosService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import com.ProjV.domain.UserSession
import com.ProjV.domain.UsuariosDTO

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
         * search user from id
         */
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

        /**
         * any register user can use
         * actulize de user information
         */
        put("{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@put call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

            val usuarioActualizado = call.receive<UsuariosDTO>()
            val filas = service.actualizarUsuario(id, usuarioActualizado)

            if (filas > 0) {
                call.respondText("Usuario actualizado correctamente")
            } else {
                call.respondText("No se pudo actualizar: Usuario no encontrado", status = HttpStatusCode.NotFound)
            }
        }

        /**
         * any register user can use
         * delete the coun of user
         */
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

    route ("/auth") {
        val service = UsuariosService


        /**
         * this post is used to initialize sesion whit user registed in database
         */
        post("/login") {
            val loginReq = call.receive<LoginRequest>()

            // Llamamos a la lógica de login del servicio
            val usuario = service.login(loginReq)
             if (usuario != null) {
                 call.sessions.set(UserSession(email = usuario.email))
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
}
