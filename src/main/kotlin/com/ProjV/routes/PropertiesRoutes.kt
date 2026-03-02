package com.ProjV.routes

import com.ProjV.services.HouseholdService
import com.ProjV.services.PropertiesService
import com.ProjV.services.TagsService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.propertiesRouting() {
    route("/properties") {

        /**
         * GET /properties
         * Lista todas las propiedades con tags e imágenes.
         */
        get {
            try {
                val propiedades = PropertiesService.listarPropiedadesCompletas()
                call.respond(HttpStatusCode.OK, propiedades)
            } catch (e: Exception) {
                call.application.environment.log.error("List Properties Error", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener propiedades"))
            }
        }

        /**
         * GET /properties/{id}
         * Detalle de una propiedad con tags e imágenes.
         */
        get("/{id}") {
            val propertyId = call.parameters["id"]?.toLongOrNull()
            if (propertyId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }
            try {
                val propiedad = PropertiesService.buscarPropiedadCompletaPorId(propertyId)
                if (propiedad != null) {
                    call.respond(HttpStatusCode.OK, propiedad)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Propiedad no encontrada"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener propiedad"))
            }
        }

        /**
         * GET /properties/tags
         * Lista todos los tags disponibles. Sin auth requerida.
         */
        get("/tags") {
            try {
                val tags = TagsService.listarTags()
                call.respond(HttpStatusCode.OK, tags)
            } catch (e: Exception) {
                call.application.environment.log.error("List Tags Error", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener tags"))
            }
        }

        /**
         * GET /properties/{id}/tags
         * Ver los tags de una propiedad específica.
         */
        get("/{id}/tags") {
            val propertyId = call.parameters["id"]?.toLongOrNull()
            if (propertyId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }
            try {
                val tags = TagsService.getTagsByProperty(propertyId)
                call.respond(HttpStatusCode.OK, tags)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener tags de la propiedad"))
            }
        }

        /**
         * GET /properties/{id}/household
         * Obtiene el hogar vinculado a una propiedad. Sin auth requerida.
         */
        get("/{id}/household") {
            val propertyId = call.parameters["id"]?.toLongOrNull()
            if (propertyId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }
            try {
                val household = HouseholdService.buscarHogarPorPropiedad(propertyId)
                if (household != null) {
                    call.respond(HttpStatusCode.OK, household)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Esta propiedad no tiene un hogar vinculado"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener el hogar"))
            }
        }

    }
}