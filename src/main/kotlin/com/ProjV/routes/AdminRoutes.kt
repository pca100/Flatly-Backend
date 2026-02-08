package com.ProjV.routes

import com.ProjV.data.Role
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
    authenticate("auth-session") {
        route("/admin") {

            /**
             * GET /admin/users
             * Retrieve all users. Sensitive data is hidden.
             */
            get("/users") {
                call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    call.respond(HttpStatusCode.OK, usuarios.map { it.toAdminResponse() })
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, "Error al listar usuarios")
                }
            }

            /**
             * GET /admin/stats
             * System-wide statistics for the dashboard.
             */
            get("/stats") {
                call.requireAdminRole() ?: return@get

                try {
                    val usuarios = UsuariosService.listarUsuarios()
                    // Assuming listarPropiedades exists in PropiedadesService (mapped to DAO)
                    val propiedades = PropiedadesService.listarPropiedades()

                    val stats = SystemStats(
                        totalUsers = usuarios.size,
                        students = usuarios.count { it.role == Role.STUDENT },
                        owners = usuarios.count { it.role == Role.OWNER },
                        admins = usuarios.count { it.role == Role.ADMIN },
                        totalProperties = propiedades.size,
                        availableProperties = propiedades.count { it.isAvailable },
                        generatedAt = LocalDateTime.now().toString()
                    )

                    call.respond(HttpStatusCode.OK, stats)
                } catch (e: Exception) {
                    call.application.environment.log.error("Stats Error", e)
                    call.respond(HttpStatusCode.InternalServerError, "Error calculando estadísticas")
                }
            }
        }
    }
}

// ========================================
// DTOs
// ========================================

@Serializable
data class AdminUserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val role: Role,
    val createdAt: String
)

@Serializable
data class SystemStats(
    val totalUsers: Int,
    val students: Int,
    val owners: Int,
    val admins: Int,
    val totalProperties: Int,
    val availableProperties: Int,
    val generatedAt: String
)

private fun UsuariosDTO.toAdminResponse(): AdminUserResponse {
    return AdminUserResponse(
        id = this.id ?: 0,
        name = this.name,
        email = this.email,
        role = this.role,
        createdAt = this.created_at?.toString() ?: ""
    )
}