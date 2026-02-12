package com.ProjV.routes

import com.ProjV.data.Role
import com.ProjV.data.UsuariosDAO
import com.ProjV.plugins.requireAdminRole
import com.ProjV.services.UsuariosService
import com.ProjV.services.PropiedadesService
import com.ProjV.domain.UsuariosDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

fun Route.adminRouting() {
    authenticate( "auth-bearer", "auth-session") {
        route("/admin") {

            // ========================================
            // USER MANAGEMENT
            // ========================================

            /**
             * GET /admin/users
             * Retrieve all users with safe data exposure.
             */
            get("/users") {
                call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    call.respond(HttpStatusCode.OK, usuarios.map { it.toAdminResponse() })
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin List Users Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al listar usuarios"))
                }
            }

            /**
             * GET /admin/users/{id}
             * Get details of a specific user.
             */
            get("/users/{id}") {
                call.requireAdminRole() ?: return@get
                val userId = call.parameters["id"]?.toLongOrNull()

                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de usuario inválido"))
                    return@get
                }

                try {
                    val usuario = UsuariosService.buscarPorId(userId)

                    if (usuario != null) {
                        call.respond(HttpStatusCode.OK, usuario.toAdminResponse())
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Get User Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener usuario"))
                }
            }

            /**
             * DELETE /admin/users/{id}
             * Delete/Ban a user from the system.
             * Admins cannot delete themselves.
             */
            delete("/users/{id}") {
                val session = call.requireAdminRole() ?: return@delete
                val userId = call.parameters["id"]?.toLongOrNull()

                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de usuario inválido"))
                    return@delete
                }

                // Prevent self-deletion
                if (userId == session.id) {
                    call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "No puedes eliminar tu propia cuenta de administrador")
                    )
                    return@delete
                }

                try {
                    val usuario = UsuariosService.buscarPorId(userId)

                    if (usuario == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
                        return@delete
                    }

                    // Perform deletion
                    val deleted = UsuariosService.borrarUsuario(userId)

                    if (deleted > 0) {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf(
                                "message" to "Usuario eliminado exitosamente",
                                "deletedUser" to usuario.toAdminResponse()
                            )
                        )
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar usuario"))
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Delete User Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar usuario"))
                }
            }

            /**
             * PUT /admin/users/{id}/role
             * Change the role of a user.
             * Useful for promoting students to owners or vice versa.
             */
            put("/users/{id}/role") {
                val session = call.requireAdminRole() ?: return@put
                val userId = call.parameters["id"]?.toLongOrNull()

                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de usuario inválido"))
                    return@put
                }

                try {
                    val request = call.receive<ChangeRoleRequest>()
                    val usuario = UsuariosService.buscarPorId(userId)

                    if (usuario == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Usuario no encontrado"))
                        return@put
                    }

                    // Validate new role
                    val newRole = try {
                        Role.valueOf(request.newRole)
                    } catch (e: IllegalArgumentException) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Rol inválido. Opciones: STUDENT, OWNER, ADMIN")
                        )
                        return@put
                    }

                    // Prevent changing own role
                    if (userId == session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No puedes cambiar tu propio rol")
                        )
                        return@put
                    }

                    // Update role
                    // Note: You'll need to add this method to UsuariosDAO
                    UsuariosDAO.actualizarRol(userId, newRole)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "message" to "Rol actualizado exitosamente",
                            "userId" to userId,
                            "oldRole" to usuario.role.toString(),
                            "newRole" to newRole.toString()
                        )
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Change Role Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al cambiar rol"))
                }
            }

            // ========================================
            // SYSTEM STATISTICS
            // ========================================

            /**
             * GET /admin/stats
             * System-wide statistics for the admin dashboard.
             */
            get("/stats") {
                call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    val propiedades = PropiedadesService.listarPropiedades()

                    val stats = SystemStats(
                        totalUsers = usuarios.size,
                        students = usuarios.count { it.role == Role.STUDENT },
                        owners = usuarios.count { it.role == Role.OWNER },
                        admins = usuarios.count { it.role == Role.ADMIN },
                        totalProperties = propiedades.size,
                        availableProperties = propiedades.count { it.isAvailable },
                        unavailableProperties = propiedades.count { !it.isAvailable },
                        averagePrice = if (propiedades.isNotEmpty()) {
                            propiedades.map { it.priceMonth }.average()
                        } else 0.0,
                        generatedAt = LocalDateTime.now().toString()
                    )

                    call.respond(HttpStatusCode.OK, stats)
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Stats Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error calculando estadísticas"))
                }
            }

            /**
             * GET /admin/stats/detailed
             * More detailed statistics including breakdown by city, etc.
             */
            get("/stats/detailed") {
                call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    val propiedades = PropiedadesService.listarPropiedades()

                    // Group properties by city
                    val propertiesByCity = propiedades.groupBy { it.city }
                        .mapValues { it.value.size }

                    // Calculate average price by city
                    val avgPriceByCity = propiedades.groupBy { it.city }
                        .mapValues {
                            if (it.value.isNotEmpty()) it.value.map { p -> p.priceMonth }.average()
                            else 0.0
                        }

                    val detailedStats = DetailedSystemStats(
                        totalUsers = usuarios.size,
                        usersByRole = mapOf(
                            "STUDENT" to usuarios.count { it.role == Role.STUDENT },
                            "OWNER" to usuarios.count { it.role == Role.OWNER },
                            "ADMIN" to usuarios.count { it.role == Role.ADMIN }
                        ),
                        totalProperties = propiedades.size,
                        propertiesByCity = propertiesByCity,
                        avgPriceByCity = avgPriceByCity,
                        propertiesByStatus = mapOf(
                            "available" to propiedades.count { it.isAvailable },
                            "unavailable" to propiedades.count { !it.isAvailable }
                        ),
                        generatedAt = LocalDateTime.now().toString()
                    )

                    call.respond(HttpStatusCode.OK, detailedStats)
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Detailed Stats Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error calculando estadísticas detalladas"))
                }
            }

            // ========================================
            // PROPERTY MANAGEMENT (ADMIN OVERSIGHT)
            // ========================================

            /**
             * GET /admin/properties
             * View all properties in the system.
             */
            get("/properties") {
                call.requireAdminRole() ?: return@get

                try {
                    val propiedades = PropiedadesService.listarPropiedades()
                    call.respond(HttpStatusCode.OK, propiedades)
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin List Properties Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al listar propiedades"))
                }
            }

            /**
             * DELETE /admin/properties/{id}
             * Delete any property (admin override).
             */
            delete("/properties/{id}") {
                call.requireAdminRole() ?: return@delete
                val propertyId = call.parameters["id"]?.toLongOrNull()

                if (propertyId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de propiedad inválido"))
                    return@delete
                }

                try {
                    val property = PropiedadesService.buscarPropiedadPorId(propertyId)

                    if (property == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Propiedad no encontrada"))
                        return@delete
                    }

                    com.ProjV.data.PropiedadesDAO.eliminarPropiedad(propertyId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Propiedad eliminada por administrador")
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Admin Delete Property Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar propiedad"))
                }
            }
        }
    }
}

// ========================================
// DTOs
// ========================================

@Serializable
data class ChangeRoleRequest(
    val newRole: String // "STUDENT", "OWNER", or "ADMIN"
)

@Serializable
data class AdminUserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val role: Role,
    val createdAt: String,
    val phone: String?,
    val avatarUrl: String?
)

@Serializable
data class SystemStats(
    val totalUsers: Int,
    val students: Int,
    val owners: Int,
    val admins: Int,
    val totalProperties: Int,
    val availableProperties: Int,
    val unavailableProperties: Int,
    val averagePrice: Double,
    val generatedAt: String
)

@Serializable
data class DetailedSystemStats(
    val totalUsers: Int,
    val usersByRole: Map<String, Int>,
    val totalProperties: Int,
    val propertiesByCity: Map<String, Int>,
    val avgPriceByCity: Map<String, Double>,
    val propertiesByStatus: Map<String, Int>,
    val generatedAt: String
)

private fun UsuariosDTO.toAdminResponse(): AdminUserResponse {
    return AdminUserResponse(
        id = this.id ?: 0,
        name = this.name,
        email = this.email,
        role = this.role,
        createdAt = this.created_at?.toString() ?: "",
        phone = this.phone,
        avatarUrl = this.avatarUrl
    )
}