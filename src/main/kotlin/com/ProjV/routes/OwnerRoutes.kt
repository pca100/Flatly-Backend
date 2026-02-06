package com.ProjV.routes

import com.ProjV.plugins.requireOwnerRole
import com.ProjV.domain.PropiedadesDTO
import com.ProjV.domain.HogaresDTO
import com.ProjV.services.HogaresService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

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
data class CreateHouseholdRequest(
    val name: String,
    val propertyId: Long?
)

@Serializable
data class AcceptTenantRequest(
    val userId: Long
)

fun Route.ownerRouting() {
    authenticate("auth-session") {
        route("/owners") {

            /**
             * POST /owners/properties
             * Publicar una nueva propiedad en alquiler
             */
            post("/properties") {
                val session = call.requireOwnerRole() ?: return@post

                val request = call.receive<CreatePropertyRequest>()

                try {
                    val nuevaPropiedad = PropiedadesDTO(
                        id = 0,
                        ownerId = session.id!!,
                        title = request.title,
                        description = request.description,
                        priceMonth = request.priceMonth,
                        city = request.city,
                        zone = request.zone,
                        rooms = request.rooms,
                        expensesIncluded = request.expensesIncluded,
                        propertiesCreatedAt = LocalDateTime.now(),
                        latitude = request.latitude,
                        longitude = request.longitude,
                        address = request.address,
                        isAvailable = true,
                        bathrooms = request.bathrooms,
                        squareMeters = request.squareMeters,
                        isFurnished = request.isFurnished
                    )

                    // TODO: Implementar PropiedadesService.registrarPropiedad
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad de crear propiedad en desarrollo",
                            "property" to nuevaPropiedad
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to (e.message ?: "Error al crear propiedad"))
                    )
                }
            }

            /**
             * GET /owners/properties
             * Obtener todas las propiedades del propietario
             */
            get("/properties") {
                val session = call.requireOwnerRole() ?: return@get

                try {
                    // TODO: Implementar PropiedadesService.buscarPorOwnerId
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad en desarrollo",
                            "ownerId" to session.id
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener propiedades")
                    )
                }
            }

            /**
             * PUT /owners/properties/{id}
             * Actualizar información de una propiedad
             */
            put("/properties/{id}") {
                val session = call.requireOwnerRole() ?: return@put

                val propertyId = call.parameters["id"]?.toLongOrNull()
                    ?: return@put call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de propiedad inválido")
                    )

                val request = call.receive<CreatePropertyRequest>()

                // TODO: Verificar que la propiedad pertenece al propietario
                // TODO: Implementar actualización de propiedad

                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf("message" to "Funcionalidad de actualización en desarrollo")
                )
            }

            /**
             * DELETE /owners/properties/{id}
             * Eliminar una propiedad
             */
            delete("/properties/{id}") {
                val session = call.requireOwnerRole() ?: return@delete

                val propertyId = call.parameters["id"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de propiedad inválido")
                    )

                // TODO: Verificar que la propiedad pertenece al propietario
                // TODO: Implementar eliminación de propiedad

                call.respond(
                    HttpStatusCode.NotImplemented,
                    mapOf("message" to "Funcionalidad de eliminación en desarrollo")
                )
            }

            /**
             * POST /owners/households
             * Crear un nuevo hogar para gestionar inquilinos
             */
            post("/households") {
                val session = call.requireOwnerRole() ?: return@post

                val request = call.receive<CreateHouseholdRequest>()

                try {
                    val nuevoHogar = HogaresDTO(
                        id = 0,
                        name = request.name,
                        createdBy = session.id!!,
                        property_id = request.propertyId ?: 0,
                        householdsCreatedAt = LocalDateTime.now()
                    )

                    // TODO: Implementar HogaresService.registrarHogar
                    call.respond(
                        HttpStatusCode.NotImplemented,
                        mapOf(
                            "message" to "Funcionalidad de crear hogar en desarrollo",
                            "household" to nuevoHogar
                        )
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al crear hogar")
                    )
                }
            }

            /**
             * POST /owners/households/{id}/accept-tenant
             * Aceptar solicitud de un inquilino para unirse al hogar
             */
            post("/households/{id}/accept-tenant") {
                val session = call.requireOwnerRole() ?: return@post

                val householdId = call.parameters["id"]?.toLongOrNull()
                    ?: return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                val request = call.receive<AcceptTenantRequest>()

                try {
                    // Verificar que el hogar pertenece al propietario
                    val hogar = HogaresService.buscarHogarPorId(householdId)

                    if (hogar == null) {
                        return@post call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Hogar no encontrado")
                        )
                    }

                    if (hogar.createdBy != session.id) {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permisos sobre este hogar")
                        )
                    }

                    // Añadir al inquilino
                    HogaresService.addMember(householdId, request.userId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Inquilino aceptado exitosamente")
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al aceptar inquilino")
                    )
                }
            }

            /**
             * DELETE /owners/households/{householdId}/tenants/{userId}
             * Remover un inquilino del hogar
             */
            delete("/households/{householdId}/tenants/{userId}") {
                val session = call.requireOwnerRole() ?: return@delete

                val householdId = call.parameters["householdId"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                val userId = call.parameters["userId"]?.toLongOrNull()
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de usuario inválido")
                    )

                try {
                    // Verificar que el hogar pertenece al propietario
                    val hogar = HogaresService.buscarHogarPorId(householdId)

                    if (hogar == null) {
                        return@delete call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Hogar no encontrado")
                        )
                    }

                    if (hogar.createdBy != session.id) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permisos sobre este hogar")
                        )
                    }

                    HogaresService.removeMember(householdId, userId)

                    call.respond(
                        HttpStatusCode.OK,
                        mapOf("message" to "Inquilino removido exitosamente")
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Error al remover inquilino")
                    )
                }
            }

            /**
             * GET /owners/households/{id}/tenants
             * Ver todos los inquilinos de un hogar
             */
            get("/households/{id}/tenants") {
                val session = call.requireOwnerRole() ?: return@get

                val householdId = call.parameters["id"]?.toLongOrNull()
                    ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "ID de hogar inválido")
                    )

                try {
                    // Verificar que el hogar pertenece al propietario
                    val hogar = HogaresService.buscarHogarPorId(householdId)

                    if (hogar == null) {
                        return@get call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Hogar no encontrado")
                        )
                    }

                    if (hogar.createdBy != session.id) {
                        return@get call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "No tienes permisos sobre este hogar")
                        )
                    }

                    val miembros = HogaresService.getMembers(householdId)

                    // Ocultar contraseñas
                    val miembrosSeguros = miembros.map {
                        it.copy(password_hash = "***HIDDEN***")
                    }

                    call.respond(HttpStatusCode.OK, miembrosSeguros)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Error al obtener inquilinos")
                    )
                }
            }
        }
    }
}