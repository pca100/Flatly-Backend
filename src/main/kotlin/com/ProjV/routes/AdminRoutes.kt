package com.ProjV.routes

import com.ProjV.data.Role
import com.ProjV.plugins.requireAdminRole
import com.ProjV.services.UsuariosService
import com.ProjV.services.PropiedadesService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable

@Serializable
data class ChangeRoleRequest(
    val newRole: Role
)

@Serializable
data class TransferPropertyRequest(
    val propertyId: Long,
    val newOwnerId: Long
)

fun Route.adminRouting() {
    authenticate("auth-session") {
        route("/admin") {

            /**
             * GET /admin/users
             * Ver todos los usuarios registrados
             */
            get("/users") {
                val session = call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()

                    // Removemos las contraseñas del response por seguridad
                    val usuariosSinPassword = usuarios.map {
                        it.copy(password_hash = "***HIDDEN***")
                    }

                    call.respond(HttpStatusCode.OK, usuariosSinPassword)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener usuarios")
                    )
                }
            }

            /**
             * GET /admin/users/{id}
             * Ver información detallada de un usuario específico
             */
            get("/users/{id}") {
                val session = call.requireAdminRole() ?: return@get

                val userId = call.parameters["id"]?.toLongOrNull()
                    ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de usuario inválido")
                    )

                try {
                    val usuario = UsuariosService.buscarPorId(userId)

                    if (usuario == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
                    } else {
                        call.respond(HttpStatusCode.OK, usuario.copy(password_hash = "***HIDDEN***"))
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener usuario")
                    )
                }
            }

            /**
             * DELETE /admin/users/{id}
             * Eliminar cualquier usuario del sistema
             */
            delete("/users/{id}") {
                val session = call.requireAdminRole() ?: return@delete

                val userId = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de usuario inválido")
                    )

                // Evitar que el admin se elimine a sí mismo
                if (userId == session.id) {
                    return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "No puedes eliminarte a ti mismo")
                    )
                }

                try {
                    val eliminado = UsuariosService.borrarUsuario(userId)

                    if (eliminado > 0) {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf(
                                "message" to "Usuario eliminado exitosamente",
                                "userId" to userId
                            )
                        )
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Usuario no encontrado")
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al eliminar usuario")
                    )
                }
            }

            /**
             * PUT /admin/users/{id}/role
             * Cambiar el rol de un usuario
             */
            put("/users/{id}/role") {
                val session = call.requireAdminRole() ?: return@put

                val userId = call.parameters["id"]?.toLongOrNull()
                    ?: return@put call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de usuario inválido")
                    )

                val request = call.receive<ChangeRoleRequest>()

                try {
                    // TODO: Implementar UsuariosService.cambiarRol(userId, newRole)
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad de cambio de rol en desarrollo",
                            "userId" to userId,
                            "newRole" to request.newRole.name
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al cambiar rol de usuario")
                    )
                }
            }

            /**
             * GET /admin/properties
             * Ver todas las propiedades del sistema
             */
            get("/properties") {
                val session = call.requireAdminRole() ?: return@get

                try {
                    val propiedades = PropiedadesService.listarPropiedades()
                    call.respond(HttpStatusCode.OK, propiedades)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener propiedades")
                    )
                }
            }

            /**
             * DELETE /admin/properties/{id}
             * Eliminar cualquier propiedad
             */
            delete("/properties/{id}") {
                val session = call.requireAdminRole() ?: return@delete

                val propertyId = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de propiedad inválido")
                    )

                try {
                    // TODO: Implementar PropiedadesService.eliminarPropiedad
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad de eliminación de propiedad en desarrollo",
                            "propertyId" to propertyId
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al eliminar propiedad")
                    )
                }
            }

            /**
             * PUT /admin/properties/transfer
             * Cambiar el propietario de una propiedad
             */
            put("/properties/transfer") {
                val session = call.requireAdminRole() ?: return@put

                val request = call.receive<TransferPropertyRequest>()

                try {
                    // Verificar que el nuevo propietario existe y tiene rol OWNER
                    val nuevoOwner = UsuariosService.buscarPorId(request.newOwnerId)

                    if (nuevoOwner == null) {
                        return@put call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Nuevo propietario no encontrado")
                        )
                    }

                    if (nuevoOwner.role != Role.OWNER) {
                        return@put call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "El usuario destino debe tener rol OWNER")
                        )
                    }

                    // TODO: Implementar PropiedadesService.cambiarPropietario
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad de transferencia en desarrollo",
                            "propertyId" to request.propertyId,
                            "newOwnerId" to request.newOwnerId
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al transferir propiedad")
                    )
                }
            }

            /**
             * GET /admin/stats
             * Obtener estadísticas generales del sistema
             */
            get("/stats") {
                val session = call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    val propiedades = PropiedadesService.listarPropiedades()

                    val stats = mapOf(
                        "totalUsuarios" to usuarios.size,
                        "totalEstudiantes" to usuarios.count { it.role == Role.STUDENT },
                        "totalPropietarios" to usuarios.count { it.role == Role.OWNER },
                        "totalAdmins" to usuarios.count { it.role == Role.ADMIN },
                        "totalPropiedades" to propiedades.size,
                        "propiedadesDisponibles" to propiedades.count { it.isAvailable },
                        "timestamp" to java.time.LocalDateTime.now().toString()
                    )

                    call.respond(HttpStatusCode.OK, stats)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener estadísticas")
                    )
                }
            }
        }
    }
}