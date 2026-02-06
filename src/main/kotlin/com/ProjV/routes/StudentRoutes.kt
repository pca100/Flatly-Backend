package com.ProjV.routes

import com.ProjV.plugins.requireStudentRole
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
             */
            post("/households/join") {
                // Validar que el usuario tenga rol STUDENT
                val session = call.requireStudentRole() ?: return@post

                val request = call.receive<JoinHouseholdRequest>()

                try {
                    // Agregar al estudiante al hogar
                    HogaresService.addMember(request.householdId, session.id!!)

                    call.respond(
                        HttpStatusCode.Created,
                        mapOf(
                            "message" to "Te has unido al hogar exitosamente",
                            "householdId" to request.householdId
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
             */
            get("/households") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val householdIds = HogaresService.getUserHouseholds(session.id!!)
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
             * DELETE /students/households/{id}/leave
             * Salir de un hogar
             */
            delete("/households/{id}/leave") {
                val session = call.requireStudentRole() ?: return@delete

                val householdId = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                try {
                    HogaresService.removeMember(householdId, session.id!!)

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

                val request = call.receive<PayBillRequest>()

                // TODO: Implementar lógica de pagos en FacturasService
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Funcionalidad de pago en desarrollo",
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

                // TODO: Implementar obtención de facturas por usuario
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf("message" to "Funcionalidad en desarrollo")
                )
            }

            /**
             * GET /students/expenses/summary
             * Obtener resumen de gastos del estudiante
             */
            get("/expenses/summary") {
                val session = call.requireStudentRole() ?: return@get

                // TODO: Implementar resumen de gastos
                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf(
                        "message" to "Resumen de gastos en desarrollo",
                        "userId" to session.id
                    )
                )
            }
        }
    }
}