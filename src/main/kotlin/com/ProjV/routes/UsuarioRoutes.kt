package com.ProjV.routes

import com.ProjV.data.*
import com.ProjV.domain.LoginRequest
import com.ProjV.services.UsuariosService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import com.ProjV.domain.UserSession
import com.ProjV.domain.UsuariosDTO

fun Route.usuarioRouting() {

    // El controlador llama al Servicio, NUNCA directamente al DAO
    val service = UsuariosService

    route("/usuarios") {

        // 1. GET: Obtener todos (Lectura)
        get {
            val lista = service.listarUsuarios()
            call.respond(lista) // Ktor convierte automáticamente la lista a JSON
        }

        // 2. GET/{id}: Obtener uno específico (Lectura)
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
    /*
        // 3. POST: Crear nuevo (Escritura)
        post {
            try {
                // Importante: El JSON debe coincidir con el DTO
                val usuario = call.receive<usersDTO>()
                val nuevoId = service.registrarUsuario(usuario)

                if (nuevoId != -1) call.respond(HttpStatusCode.Created, nuevoId)
                else call.respond(HttpStatusCode.Conflict, "El email ya existe")
            } catch (e: Exception) {
                call.respondText("Error en los datos: ${e.message}", status = HttpStatusCode.BadRequest)
            }
        }
        */


        // 4. PUT/{id}: Actualizar (Modificación)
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

        // 5. DELETE/{id}: Borrar (Eliminación)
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

    fun Route.usuarioRouting() {
        val service = UsuariosService

        // Bloque de Autenticación (Login/Logout)
        route("/auth") {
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

            get("/logout") {
                call.sessions.clear<UserSession>()
                call.respondText("Sesión cerrada correctamente.")
            }

            get("/logout") {
                call.sessions.clear<UserSession>()
                call.respondText("Sesión cerrada correctamente.")
            }
        }
    }

}