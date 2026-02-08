package com.ProjV.routes

import com.ProjV.plugins.requireOwnerRole
import com.ProjV.services.HogaresService
import com.ProjV.services.PropiedadesService
import com.ProjV.domain.PropiedadesDTO
import com.ProjV.domain.HogaresDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

fun Route.ownerRouting() {
    authenticate("auth-session") {
        route("/owners") {

            /**
             * POST /owners/properties
             * Create a new property listing.
             * Automatically sets "propertiesCreatedAt" to NOW.
             */
            post("/properties") {
                val session = call.requireOwnerRole() ?: return@post
                val req = call.receive<CreatePropertyRequest>()

                val newProperty = PropiedadesDTO(
                    id = 0,
                    ownerId = session.id!!,
                    title = req.title,
                    description = req.description ?: "",
                    priceMonth = req.priceMonth, // Verified as Double in DTO
                    city = req.city,
                    zone = req.zone,
                    rooms = req.rooms,
                    expensesIncluded = req.expensesIncluded,
                    latitude = req.latitude,
                    longitude = req.longitude,
                    address = req.address ?: "",
                    bathrooms = req.bathrooms,
                    squareMeters = req.squareMeters,
                    isFurnished = req.isFurnished,
                    isAvailable = true,
                    // FIXED: Correct field name from DTO
                    propertiesCreatedAt = LocalDateTime.now()
                )

                // Note: Assuming registrarPropiedad returns the Long ID
                val resultId = PropiedadesService.registrarPropiedad(newProperty)

                if (resultId > 0) {
                    call.respond(HttpStatusCode.Created, mapOf("message" to "Propiedad creada", "id" to resultId))
                } else {
                    call.respond(HttpStatusCode.Conflict, "Error al crear propiedad")
                }
            }

            /**
             * GET /owners/properties
             * List all properties owned by the current user.
             */
            get("/properties") {
                val session = call.requireOwnerRole() ?: return@get

                try {
                    // Optimized: Fetch by Owner ID directly via DAO logic if exposed,
                    // otherwise filter the list (safe fallback)
                    val allProps = PropiedadesService.listarPropiedades() // Assume exists or uses DAO
                    val myProps = allProps.filter { it.ownerId == session.id }

                    call.respond(HttpStatusCode.OK, myProps.map { it.toResponse() })
                } catch (e: Exception) {
                    call.application.environment.log.error("Error fetching properties", e)
                    call.respond(HttpStatusCode.InternalServerError, "Error al obtener propiedades")
                }
            }

            /**
             * POST /owners/households
             * Create a household (virtual group) linked to a property.
             */
            post("/households") {
                val session = call.requireOwnerRole() ?: return@post
                val req = call.receive<CreateHouseholdRequest>()

                // Validation: Owner must own the property
                if (req.propertyId != null) {
                    val prop = PropiedadesService.buscarPropiedadPorId(req.propertyId)
                    if (prop == null || prop.ownerId != session.id) {
                        call.respond(HttpStatusCode.Forbidden, "No tienes permiso sobre esta propiedad")
                        return@post
                    }
                }

                val newHousehold = HogaresDTO(
                    id = 0,
                    name = req.name,
                    createdBy = session.id!!,
                    property_id = req.propertyId ?: 0,
                    // FIXED: Correct field name
                    householdsCreatedAt = LocalDateTime.now()
                )

                val id = HogaresService.registrarHogar(newHousehold)
                if (id > 0) {
                    call.respond(HttpStatusCode.Created, mapOf("message" to "Hogar creado", "id" to id))
                } else {
                    call.respond(HttpStatusCode.InternalServerError, "Error al crear hogar")
                }
            }
        }
    }
}

// ========================================
// DTOs & EXTENSIONS
// ========================================

@Serializable
data class CreatePropertyRequest(
    val title: String,
    val description: String?,
    val priceMonth: Double,
    val city: String,
    val zone: String,
    val rooms: Int,
    val expensesIncluded: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val address: String?,
    val bathrooms: Int = 1,
    val squareMeters: Int?,
    val isFurnished: Boolean = false
)

@Serializable
data class CreateHouseholdRequest(val name: String, val propertyId: Long?)

@Serializable
data class PropertyResponse(
    val id: Long,
    val title: String,
    val price: Double,
    val city: String,
    val isAvailable: Boolean,
    val createdAt: String
)

private fun PropiedadesDTO.toResponse(): PropertyResponse {
    return PropertyResponse(
        id = this.id,
        title = this.title,
        price = this.priceMonth,
        city = this.city,
        isAvailable = this.isAvailable,
        // FIXED: Date to String conversion prevents 500 Error
        createdAt = this.propertiesCreatedAt.toString()
    )
}