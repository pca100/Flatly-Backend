package com.ProjV.routes

import com.ProjV.data.HouseholdMemberDAO
import com.ProjV.plugins.requireOwnerRole
import com.ProjV.services.HouseholdService
import com.ProjV.services.PropertiesService
import com.ProjV.domain.PropertiesDTO
import com.ProjV.domain.HouseholdsDTO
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

            // ========================================
            // PROPERTIES MANAGEMENT
            // ========================================

            /**
             * POST /owners/properties
             * Create a new property listing.
             */
            post("/properties") {
                val session = call.requireOwnerRole() ?: return@post
                val req = call.receive<CreatePropertyRequest>()

                val newProperty = PropertiesDTO(
                    id = 0,
                    ownerId = session.id!!,
                    title = req.title,
                    description = req.description,
                    priceMonth = req.priceMonth,
                    city = req.city,
                    zone = req.zone,
                    rooms = req.rooms,
                    expensesIncluded = req.expensesIncluded,
                    latitude = req.latitude,
                    longitude = req.longitude,
                    address = req.address,
                    bathrooms = req.bathrooms,
                    squareMeters = req.squareMeters,
                    isFurnished = req.isFurnished,
                    isAvailable = true,
                    propertiesCreatedAt = LocalDateTime.now()
                )

                try {
                    val resultId = PropertiesService.addPropiedadCompleta(
                        propiedad = newProperty,
                        tagIds = req.tagIds,
                        imageUrls = req.imageUrls
                    )

                    if (resultId > 0) {
                        val created = PropertiesService.buscarPropiedadCompletaPorId(resultId)
                        call.respond(HttpStatusCode.Created, created!!)
                    } else {
                        call.respond(
                            HttpStatusCode.Conflict,
                            mapOf("error" to "Ya existe una propiedad en esas coordenadas")
                        )
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Create Property Error: ${e.message}", e)
                    e.printStackTrace()
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al crear propiedad: ${e.message}"))
                }
            }

            /**
             * GET /owners/properties
             * List all properties owned by the current user.
             */
            get("/properties") {
                val session = call.requireOwnerRole() ?: return@get

                try {
                    val allProps = PropertiesService.listarPropiedades()
                    val myProps = allProps.filter { it.ownerId == session.id }

                    call.respond(HttpStatusCode.OK, myProps.map { it.toOwnerPropertyResponse() })
                } catch (e: Exception) {
                    call.application.environment.log.error("List Properties Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener propiedades"))
                }
            }

            /**
             * DELETE /owners/properties/{id}
             * Delete a property listing.
             * Only the owner can delete their own properties.
             */
            delete("/properties/{id}") {
                val session = call.requireOwnerRole() ?: return@delete
                val propertyId = call.parameters["id"]?.toLongOrNull()

                if (propertyId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de propiedad inválido"))
                    return@delete
                }

                try {
                    val property = PropertiesService.buscarPropiedadPorId(propertyId)

                    if (property == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Propiedad no encontrada"))
                        return@delete
                    }

                    // Verify ownership
                    if (property.ownerId != session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permiso para eliminar esta propiedad")
                        )
                        return@delete
                    }

                    // Delete the property
                    // Note: You'll need to add this method to PropiedadesService
                    // For now, calling DAO directly
                    com.ProjV.data.PropertiesDAO.deleteProperty(propertyId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Propiedad eliminada exitosamente")
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Delete Property Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar propiedad"))
                }
            }

            // ========================================
            // HOUSEHOLDS MANAGEMENT
            // ========================================

            /**
             * POST /owners/households
             * Create a household (virtual group) linked to a property.
             */
            post("/households") {
                val session = call.requireOwnerRole() ?: return@post
                val req = call.receive<CreateHouseholdRequest>()

                // Validación: si viene propertyId, el owner debe ser dueño de esa propiedad
                if (req.propertyId != null) {
                    val prop = PropertiesService.buscarPropiedadPorId(req.propertyId)
                    if (prop == null || prop.ownerId != session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permiso sobre esta propiedad")
                        )
                        return@post
                    }
                }

                try {
                    val newHousehold = HouseholdsDTO(
                        id = 0,
                        name = req.name,
                        createdBy = session.id!!,
                        property_id = req.propertyId ?: 0L,
                        householdsCreatedAt = LocalDateTime.now()
                    )

                    val id = HouseholdService.registrarHogar(newHousehold)

                    if (id > 0) {
                        call.respond(
                            HttpStatusCode.Created,
                            CreateHouseholdResponse("Hogar creado exitosamente", id)
                        )
                    } else {
                        call.respond(
                            HttpStatusCode.InternalServerError,
                            mapOf("error" to "Error al crear hogar")
                        )
                    }
                } catch (e: Exception) {
                    call.application.environment.log.error("Create Household Error", e)
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al crear hogar: ${e.message}")
                    )
                }
            }

            /**
             * GET /owners/households/{id}/tenants
             * Get all tenants (members) of a specific household.
             * Only the creator of the household can view this.
             */
            get("/households/{id}/tenants") {
                val session = call.requireOwnerRole() ?: return@get
                val householdId = call.parameters["id"]?.toLongOrNull()

                if (householdId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de hogar inválido"))
                    return@get
                }

                try {
                    val household = HouseholdService.buscarHogarPorId(householdId)

                    if (household == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Hogar no encontrado"))
                        return@get
                    }

                    // Verify ownership
                    if (household.createdBy != session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permiso para ver los inquilinos de este hogar")
                        )
                        return@get
                    }

                    // Get members
                    val members = HouseholdMemberDAO.getMembersByHousehold(householdId)

                    call.respond(
                        HttpStatusCode.OK,
                        HouseholdTenantsResponse(
                            householdId = householdId,
                            householdName = household.name,
                            tenantCount = members.size,
                            tenants = members.map {
                                TenantInfo(
                                    id = it.id ?: 0,
                                    name = it.name,
                                    email = it.email,
                                    phone = it.phone ?: "",
                                    role = it.role.toString()
                                )
                            }
                        )
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Get Tenants Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener inquilinos"))
                }
            }

            /**
             * DELETE /owners/households/{id}
             * Delete a household.
             * Only the creator can delete their household.
             */
            delete("/households/{id}") {
                val session = call.requireOwnerRole() ?: return@delete
                val householdId = call.parameters["id"]?.toLongOrNull()

                if (householdId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de hogar inválido"))
                    return@delete
                }

                try {
                    val household = HouseholdService.buscarHogarPorId(householdId)

                    if (household == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Hogar no encontrado"))
                        return@delete
                    }

                    // Verify ownership
                    if (household.createdBy != session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permiso para eliminar este hogar")
                        )
                        return@delete
                    }

                    // Delete household
                    // Note: This will cascade delete members due to ON DELETE CASCADE
                    // You'll need to add this method to HogaresDAO
                    com.ProjV.data.HouseholdDAO.deleteHousehold(householdId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Hogar eliminado exitosamente")
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Delete Household Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al eliminar hogar"))
                }
            }

            /**
             * DELETE /owners/households/{householdId}/tenants/{userId}
             * Remove a tenant from a household.
             * Only the owner can remove tenants.
             */
            delete("/households/{householdId}/tenants/{userId}") {
                val session = call.requireOwnerRole() ?: return@delete
                val householdId = call.parameters["householdId"]?.toLongOrNull()
                val userId = call.parameters["userId"]?.toLongOrNull()

                if (householdId == null || userId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "IDs inválidos"))
                    return@delete
                }

                try {
                    val household = HouseholdService.buscarHogarPorId(householdId)

                    if (household == null) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Hogar no encontrado"))
                        return@delete
                    }

                    // Verify ownership
                    if (household.createdBy != session.id) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permiso para remover inquilinos de este hogar")
                        )
                        return@delete
                    }

                    // Remove member
                    HouseholdMemberDAO.removeMember(householdId, userId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Inquilino removido del hogar exitosamente")
                    )
                } catch (e: Exception) {
                    call.application.environment.log.error("Remove Tenant Error", e)
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al remover inquilino"))
                }
            }
        }
    }
}

// ========================================
// DTOs & EXTENSIONS
// ========================================


@Serializable
data class CreateHouseholdRequest(
    val name: String,
    val propertyId: Long?
)

@Serializable
data class OwnerPropertyResponse(
    val id: Long,
    val title: String,
    val price: Double,
    val city: String,
    val zone: String,
    val rooms: Int,
    val isAvailable: Boolean,
    val createdAt: String
)

@Serializable
data class HouseholdTenantsResponse(
    val householdId: Long,
    val householdName: String,
    val tenantCount: Int,
    val tenants: List<TenantInfo>
)

@Serializable
data class TenantInfo(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String,
    val role: String
)

private fun PropertiesDTO.toOwnerPropertyResponse(): OwnerPropertyResponse {
    return OwnerPropertyResponse(
        id = this.id,
        title = this.title,
        price = this.priceMonth,
        city = this.city,
        zone = this.zone,
        rooms = this.rooms,
        isAvailable = this.isAvailable,
        createdAt = this.propertiesCreatedAt.toString()
    )
}
@Serializable
data class CreatePropertyResponse(val message: String, val id: Long)

@Serializable
data class CreateHouseholdResponse(val message: String, val id: Long)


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
    val isFurnished: Boolean = false,
    val tagIds: List<Long> = emptyList(),       // IDs de tags existentes
    val imageUrls: List<String> = emptyList()   // URLs de imágenes
)