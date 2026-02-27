package com.ProjV.routes

import com.ProjV.services.PropertiesService
import com.ProjV.services.TagsService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.propertiesRouting() {
    route("/properties") {

        /**
         * GET /properties
         * Lista todas las propiedades disponibles.
         * Soporta filtros opcionales por query params:
         * ?city=Valencia&minPrice=300&maxPrice=700&rooms=3
         * ?minLat=39.4&maxLat=39.6&minLon=-0.5&maxLon=-0.3  ← para el mapa
         */
        get {
            try {
                val city = call.request.queryParameters["city"]
                val minPrice = call.request.queryParameters["minPrice"]?.toDoubleOrNull()
                val maxPrice = call.request.queryParameters["maxPrice"]?.toDoubleOrNull()
                val rooms = call.request.queryParameters["rooms"]?.toIntOrNull()
                val furnished = call.request.queryParameters["furnished"]?.toBooleanStrictOrNull()
                val minLat = call.request.queryParameters["minLat"]?.toDoubleOrNull()
                val maxLat = call.request.queryParameters["maxLat"]?.toDoubleOrNull()
                val minLon = call.request.queryParameters["minLon"]?.toDoubleOrNull()
                val maxLon = call.request.queryParameters["maxLon"]?.toDoubleOrNull()

                var propiedades = PropertiesService.listarPropiedadesCompletas()  // ← cambiado
                    .filter { it.isAvailable }

                if (city != null) propiedades = propiedades.filter { it.city.contains(city, ignoreCase = true) }
                if (minPrice != null) propiedades = propiedades.filter { it.priceMonth >= minPrice }
                if (maxPrice != null) propiedades = propiedades.filter { it.priceMonth <= maxPrice }
                if (rooms != null) propiedades = propiedades.filter { it.rooms >= rooms }
                if (furnished != null) propiedades = propiedades.filter { it.isFurnished == furnished }
                if (minLat != null && maxLat != null && minLon != null && maxLon != null) {
                    propiedades = propiedades.filter { p ->
                        p.latitude != null && p.longitude != null &&
                                p.latitude in minLat..maxLat &&
                                p.longitude in minLon..maxLon
                    }
                }

                call.respond(HttpStatusCode.OK, propiedades)
            } catch (e: Exception) {
                call.application.environment.log.error("List Properties Error", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Error al obtener propiedades"))
            }
        }

        get("/{id}") {
            val propertyId = call.parameters["id"]?.toLongOrNull()
            if (propertyId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID inválido"))
                return@get
            }
            try {
                val propiedad = PropertiesService.buscarPropiedadCompletaPorId(propertyId)  // ← cambiado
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
    }
}