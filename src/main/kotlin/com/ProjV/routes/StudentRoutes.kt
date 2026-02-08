package com.ProjV.routes

import com.ProjV.data.HouseholdMemberDAO
import com.ProjV.plugins.requireStudentRole
import com.ProjV.services.HogaresService
import com.ProjV.domain.HogaresDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable

fun Route.studentRouting() {
    authenticate("auth-session") {
        route("/students") {

            /**
             * POST /students/households/join
             * Request to join an existing household.
             * Use this when a student has a code or ID for a home.
             */
            post("/households/join") {
                val session = call.requireStudentRole() ?: return@post
                val request = call.receive<JoinHouseholdRequest>()

                val hogar = HogaresService.buscarHogarPorId(request.householdId)
                if (hogar == null) {
                    call.respond(HttpStatusCode.NotFound, "Hogar no encontrado")
                    return@post
                }

                try {
                    // Logic: Check if already a member is handled by DB constraints usually
                    HouseholdMemberDAO.addMember(request.householdId, session.id!!)
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Te has unido al hogar exitosamente"))
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, "Error al unirse al hogar (¿Ya eres miembro?)")
                }
            }

            /**
             * GET /students/households/me
             * Get details of the student's current household.
             * Fixes the previous error by using the DAO directly.
             */
            get("/households/me") {
                val session = call.requireStudentRole() ?: return@get

                // FIXED: Direct call to DAO to find the household ID
                val householdIds = HouseholdMemberDAO.getHouseholdsByUser(session.id!!)
                val myHouseholdId = householdIds.firstOrNull()

                if (myHouseholdId != null) {
                    val hogar = HogaresService.buscarHogarPorId(myHouseholdId)
                    if (hogar != null) {
                        call.respond(HttpStatusCode.OK, hogar.toResponse())
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Datos del hogar no encontrados")
                    }
                } else {
                    call.respond(HttpStatusCode.NotFound, "No perteneces a ningún hogar aún")
                }
            }
        }
    }
}

// ========================================
// DTOs & EXTENSIONS
// ========================================

@Serializable
data class JoinHouseholdRequest(val householdId: Long)

@Serializable
data class StudentHouseholdResponse(
    val id: Long,
    val name: String,
    val createdAt: String
)

private fun HogaresDTO.toResponse(): StudentHouseholdResponse {
    return StudentHouseholdResponse(
        id = this.id,
        name = this.name,
        // FIXED: Using the correct field name from your DTO
        createdAt = this.householdsCreatedAt.toString()
    )
}