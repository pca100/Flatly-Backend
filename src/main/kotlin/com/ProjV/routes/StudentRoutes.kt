package com.ProjV.routes

import com.ProjV.plugins.*
import com.ProjV.services.HogaresService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable

@Serializable
data class JoinHouseholdRequest(
    val householdId: Long
)

@Serializable
data class PayBillRequest(
    val billId: Long,
    val amount: Double
)

fun Route.studentRouting() {
    authenticate("auth-session") {
        route("/students") {

            /**
             * POST /students/households/join
             * Solicitud para unirse a un hogar
             * YA NO NECESITAS ENVIAR userId - se obtiene de la sesión
             */
            post("/households/join") {
                // Validar rol de estudiante
                val session = call.requireStudentRole() ?: return@post

                // Obtener ID de usuario desde la sesión (sin parámetros en URL)
                val userId = call.requireUserId() ?: return@post

                val request = call.receive<JoinHouseholdRequest>()

                try {
                    // Verificar que el hogar existe
                    val hogar = HogaresService.buscarHogarPorId(request.householdId)

                    if (hogar == null) {
                        return@post call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Hogar no encontrado")
                        )
                    }

                    // Agregar al estudiante al hogar
                    HogaresService.addMember(request.householdId, userId)

                    call.respond(
                        HttpStatusCode.Created,
                        mapOf(
                            "message" to "Te has unido al hogar exitosamente",
                            "householdId" to request.householdId,
                            "householdName" to hogar.name
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to (e.message ?: "Error al unirse al hogar"))
                    )
                }
            }

            /**
             * GET /students/households
             * Obtener todos los hogares a los que pertenece el estudiante
             * YA NO NECESITAS ENVIAR userId
             */
            get("/households") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                try {
                    val householdIds = HogaresService.getUserHouseholds(userId)
                    val households = householdIds.mapNotNull {
                        HogaresService.buscarHogarPorId(it)
                    }

                    call.respond(HttpStatusCode.OK, households)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener hogares")
                    )
                }
            }

            /**
             * GET /students/households/{id}
             * Obtener detalles de un hogar específico
             */
            get("/households/{id}") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                val householdId = call.parameters["id"]?.toLongOrNull()
                    ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                try {
                    val hogar = HogaresService.buscarHogarPorId(householdId)

                    if (hogar == null) {
                        return@get call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Hogar no encontrado")
                        )
                    }

                    // Verificar que el usuario pertenece a este hogar
                    val miembros = HogaresService.getMembers(householdId)
                    val esMiembro = miembros.any { it.id == userId }

                    if (!esMiembro) {
                        return@get call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No perteneces a este hogar")
                        )
                    }

                    // Devolver información del hogar con sus miembros
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "household" to hogar,
                            "members" to miembros.map { it.copy(password_hash = "***HIDDEN***") }
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener hogar")
                    )
                }
            }

            /**
             * DELETE /students/households/{id}/leave
             * Salir de un hogar
             */
            delete("/households/{id}/leave") {
                val session = call.requireStudentRole() ?: return@delete
                val userId = call.requireUserId() ?: return@delete

                val householdId = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                try {
                    HogaresService.removeMember(householdId, userId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Has salido del hogar exitosamente")
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al salir del hogar")
                    )
                }
            }

            /**
             * POST /students/bills/pay
             * Pagar una factura (registrar pago)
             */
            post("/bills/pay") {
                val session = call.requireStudentRole() ?: return@post
                val userId = call.requireUserId() ?: return@post

                val request = call.receive<PayBillRequest>()

                // TODO: Implementar lógica de pagos en FacturasService
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Funcionalidad de pago en desarrollo",
                        "userId" to userId,
                        "billId" to request.billId,
                        "amount" to request.amount
                    )
                )
            }

            /**
             * GET /students/bills
             * Obtener todas las facturas pendientes del estudiante
             */
            get("/bills") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                // TODO: Implementar obtención de facturas por usuario
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Funcionalidad en desarrollo",
                        "userId" to userId
                    )
                )
            }

            /**
             * GET /students/bills/{id}
             * Obtener detalles de una factura específica
             */
            get("/bills/{id}") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                val billId = call.parameters["id"]?.toLongOrNull()
                    ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de factura inválido")
                    )

                // TODO: Implementar obtención de factura con verificación de permisos
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Funcionalidad en desarrollo",
                        "billId" to billId,
                        "userId" to userId
                    )
                )
            }

            /**
             * GET /students/expenses/summary
             * Obtener resumen de gastos del estudiante
             */
            get("/expenses/summary") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                // TODO: Implementar resumen de gastos
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Resumen de gastos en desarrollo",
                        "userId" to userId
                    )
                )
            }

            /**
             * GET /students/expenses/history
             * Obtener historial de gastos del estudiante
             * Parámetros opcionales: ?year=2024&month=1
             */
            get("/expenses/history") {
                val session = call.requireStudentRole() ?: return@get
                val userId = call.requireUserId() ?: return@get

                val year = call.request.queryParameters["year"]?.toIntOrNull()
                val month = call.request.queryParameters["month"]?.toIntOrNull()

                // TODO: Implementar historial de gastos con filtros
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Historial en desarrollo",
                        "userId" to userId,
                        "filters" to mapOf(
                            "year" to year,
                            "month" to month
                        )
                    )
                )
            }
        }
    }
}