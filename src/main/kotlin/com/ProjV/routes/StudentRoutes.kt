package com.ProjV.routes

import com.ProjV.data.BillSplitsDAO
import com.ProjV.data.BillType
import com.ProjV.data.HouseholdMemberDAO
import com.ProjV.domain.BillSplitDTO
import com.ProjV.domain.BillsDTO
import com.ProjV.domain.CreateBillRequest
import com.ProjV.domain.SplitRequest
import com.ProjV.plugins.requireStudentRole
import com.ProjV.services.BillsService
import com.ProjV.services.HouseholdService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable

fun Route.studentRouting() {
    authenticate("auth-session") {
        route("/students") {

            // ========================================
            // HOUSEHOLDS MANAGEMENT
            // ========================================

            /**
             * POST /students/households/join
             * Request to join an existing household using an invite code or ID.
             */
            post("/households/join") {
                val session = call.requireStudentRole() ?: return@post
                val request = call.receive<JoinHouseholdRequest>()

                val hogar = HouseholdService.buscarHogarPorId(request.householdId)
                if (hogar == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Hogar no encontrado"))
                    return@post
                }

                try {
                    HouseholdMemberDAO.addMember(request.householdId, session.id!!)
                    call.respond(
                        HttpStatusCode.Created,
                        mapOf(
                            "message" to "Te has unido al hogar exitosamente",
                            "householdId" to request.householdId,
                            "householdName" to hogar.name
                        )
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Join Household Error", e)
                    call.respond(
                        HttpStatusCode.Conflict,
                        mapOf("error" to "No se pudo unir al hogar (puede que ya seas miembro)")
                    )
                }
            }

            /**
             * GET /students/households/me
             * Get details of the student's current household.
             */
            get("/households/me") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val householdIds = HouseholdMemberDAO.getHouseholdsByUser(session.id!!)
                    val myHouseholdId = householdIds.firstOrNull()

                    if (myHouseholdId != null) {
                        val hogar = HouseholdService.buscarHogarPorId(myHouseholdId)
                        if (hogar != null) {
                            // Get household members
                            val members = HouseholdMemberDAO.getMembersByHousehold(myHouseholdId)

                            call.respond(
                                HttpStatusCode.OK,
                                StudentHouseholdDetailResponse(
                                    id = hogar.id,
                                    name = hogar.name,
                                    createdAt = hogar.householdsCreatedAt.toString(),
                                    memberCount = members.size,
                                    members = members.map {
                                        SimpleMemberInfo(
                                            id = it.id ?: 0,
                                            name = it.name,
                                            email = it.email
                                        )
                                    }
                                )
                            )
                        } else {
                            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Datos del hogar no encontrados"))
                        }
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "No perteneces a ningún hogar aún")
                        )
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Get My Household Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener datos del hogar"))
                }
            }

            /**
             * DELETE /students/households/me
             * Leave the current household.
             */
            delete("/households/me") {
                val session = call.requireStudentRole() ?: return@delete

                try {
                    val householdIds = HouseholdMemberDAO.getHouseholdsByUser(session.id!!)
                    val myHouseholdId = householdIds.firstOrNull()

                    if (myHouseholdId != null) {
                        HouseholdMemberDAO.removeMember(myHouseholdId, session.id!!)
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf("message" to "Has abandonado el hogar exitosamente")
                        )
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No perteneces a ningún hogar"))
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Leave Household Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al abandonar el hogar"))
                }
            }

            // ========================================
            // EXPENSES MANAGEMENT
            // ========================================
            /**
             * POST /students/households/bills
             * Crea un nuevo gasto en el hogar del estudiante autenticado.
             * El estudiante debe ser miembro de un hogar.
             */
            post("/households/bills") {
                val session = call.requireStudentRole() ?: return@post

                val householdIds = HouseholdMemberDAO.getHouseholdsByUser(session.id!!)
                val householdId = householdIds.firstOrNull()

                if (householdId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "No perteneces a ningún hogar"))
                    return@post
                }

                val req = call.receive<CreateBillRequest>()

                try {
                    val newBill = BillsDTO(
                        id = 0,
                        household_id = householdId,
                        type = req.type,
                        amount_total = req.amountTotal,
                        period_year = req.periodYear,
                        period_month = req.periodMonth,
                        due_date = java.time.LocalDate.parse(req.dueDate),
                        created_by = session.id!!,
                        created_at = java.time.LocalDateTime.now()
                    )

                    // Si el frontend envía splits, usarlos. Si no, dividir equitativamente.
                    val splits = if (req.splits.isNotEmpty()) {
                        val splitsTotal = req.splits.sumOf { it.amount }
                        if (Math.abs(splitsTotal - req.amountTotal) > 0.01) {
                            call.respond(
                                HttpStatusCode.BadRequest,
                                mapOf("error" to "La suma de los repartos (${splitsTotal}) no coincide con el importe total (${req.amountTotal})")
                            )
                            return@post
                        }
                        req.splits.map { BillSplitDTO(billId = 0, userId = it.userId, amount = it.amount) }
                    } else {
                        // Auto-dividir entre todos los miembros del hogar
                        val members = HouseholdMemberDAO.getMembersByHousehold(householdId)
                        if (members.isEmpty()) {
                            call.respond(HttpStatusCode.BadRequest, mapOf("error" to "El hogar no tiene miembros"))
                            return@post
                        }
                        val amountPerMember = Math.round(req.amountTotal / members.size * 100.0) / 100.0
                        members.map { BillSplitDTO(billId = 0, userId = it.id!!, amount = amountPerMember) }
                    }

                    val billId = BillsService.createBillWithSplits(newBill, splits)
                    call.respond(HttpStatusCode.Created, CreateBillResponse("Gasto creado exitosamente", billId))

                } catch (e: Exception) {
                    call.application.environment.log.error("Create Bill Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al crear el gasto: ${e.message}"))
                }
            }

            /**
             * GET /students/expenses
             * Get all pending bills/expenses for the current user.
             */
            get("/expenses") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val splits = BillSplitsDAO.getSplitsByUser(session.id!!)

                    call.respond(
                        HttpStatusCode.OK,
                        splits.map {
                            StudentExpenseResponse(
                                billId = it.billId,
                                amount = it.amount,
                                // Note: You'll need to join with Bills table to get these details
                                // This is a simplified version
                                description = "Gasto del hogar",
                                status = "pending"
                            )
                        }
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Get Expenses Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener gastos"))
                }
            }

            /**
             * GET /students/expenses/history?year=2026&month=2
             * Get expense history filtered by year and month.
             */
            get("/expenses/history") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val year = call.request.queryParameters["year"]?.toIntOrNull()
                    val month = call.request.queryParameters["month"]?.toIntOrNull()

                    // Basic validation
                    if (year != null && (year < 2020 || year > 2100)) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Año inválido"))
                        return@get
                    }
                    if (month != null && (month < 1 || month > 12)) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Mes inválido"))
                        return@get
                    }

                    // Get all user expenses
                    val splits = BillSplitsDAO.getSplitsByUser(session.id!!)

                    // TODO: Implement proper filtering with Bills table join
                    // For now, return all splits
                    call.respond(
                        HttpStatusCode.OK,
                        ExpenseHistoryResponse(
                            year = year,
                            month = month,
                            total = splits.sumOf { it.amount },
                            expenses = splits.map {
                                ExpenseHistoryItem(
                                    billId = it.billId,
                                    amount = it.amount,
                                    date = "2026-02-01", // Placeholder
                                    type = "OTHER" // Placeholder
                                )
                            }
                        )
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Get Expense History Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener historial"))
                }
            }

            /**
             * GET /students/expenses/summary
             * Get a summary of expenses (total debt, upcoming payments, etc.)
             */
            get("/expenses/summary") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val totalDebt = BillSplitsDAO.getTotalDebtByUser(session.id!!)
                    val splits = BillSplitsDAO.getSplitsByUser(session.id!!)

                    call.respond(
                        HttpStatusCode.OK,
                        ExpenseSummaryResponse(
                            totalDebt = totalDebt,
                            pendingBills = splits.size,
                            thisMonthTotal = totalDebt // Simplified - should filter by month
                        )
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Get Expense Summary Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al calcular resumen"))
                }
            }
            // Dentro de studentRouting() -> route("/students")
            get("/households/myBills") {
                // Extraemos el usuario de la cookie automáticamente
                val session = call.requireStudentRole() ?: return@get

                try {
                    // Buscamos las facturas del hogar al que pertenece este usuario
                    val bills = BillsService.getMyHouseholdBills(session.id!!)

                    if (bills.isEmpty()) {
                        call.respond(HttpStatusCode.OK, emptyList<BillsDTO>())
                    } else {
                        call.respond(HttpStatusCode.OK, bills)
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener las facturas"))
                }
            }
            /**
             * GET /students/households/me/members
             * Obtiene los miembros del hogar al que pertenece el estudiante autenticado.
             */
            get("/households/me/members") {
                val session = call.requireStudentRole() ?: return@get

                try {
                    val householdIds = HouseholdMemberDAO.getHouseholdsByUser(session.id!!)
                    val householdId = householdIds.firstOrNull()

                    if (householdId == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No perteneces a ningún hogar"))
                        return@get
                    }

                    val members = HouseholdMemberDAO.getMembersByHousehold(householdId)

                    call.respond(
                        HttpStatusCode.OK,
                        members.map {
                            SimpleMemberInfo(
                                id = it.id ?: 0,
                                name = it.name,
                                email = it.email
                            )
                        }
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Get Household Members Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener los miembros del hogar"))
                }
            }
        }
    }
}

// ========================================
// DTOs
// ========================================

@Serializable
data class JoinHouseholdRequest(val householdId: Long)

@Serializable
data class StudentHouseholdDetailResponse(
    val id: Long,
    val name: String,
    val createdAt: String,
    val memberCount: Int,
    val members: List<SimpleMemberInfo>
)

@Serializable
data class SimpleMemberInfo(
    val id: Long,
    val name: String,
    val email: String
)

@Serializable
data class StudentExpenseResponse(
    val billId: Long,
    val amount: Double,
    val description: String,
    val status: String
)

@Serializable
data class ExpenseHistoryResponse(
    val year: Int?,
    val month: Int?,
    val total: Double,
    val expenses: List<ExpenseHistoryItem>
)

@Serializable
data class ExpenseHistoryItem(
    val billId: Long,
    val amount: Double,
    val date: String,
    val type: String
)

@Serializable
data class ExpenseSummaryResponse(
    val totalDebt: Double,
    val pendingBills: Int,
    val thisMonthTotal: Double
)

@Serializable
data class CreateBillRequest(
    val type: BillType,
    val amountTotal: Double,
    val periodYear: Int,
    val periodMonth: Int,
    val dueDate: String,
    val splits: List<SplitRequest> = emptyList()  // ← añadir = emptyList()
)

@Serializable
data class CreateBillResponse(
    val message: String,
    val billId: Long
)