package com.ProjV.routes

/*
fun Route.propiedadesRouting() {
    route("/properties") {

        // GET todas las propiedades con filtros opcionales
        get {
            val city = call.request.queryParameters["city"]
            val minPrice = call.request.queryParameters["minPrice"]?.toDoubleOrNull()
            val maxPrice = call.request.queryParameters["maxPrice"]?.toDoubleOrNull()

            val properties = if (city != null || minPrice != null || maxPrice != null) {
                PropiedadesService.buscarPropiedades(city, minPrice, maxPrice, null, null)
            } else {
                PropiedadesService.listarPropiedades()
            }

            call.respond(properties)
        }

        // GET propiedad con tags e imágenes
        get("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest)

            val property = PropiedadesService.buscarPropiedadPorId(id)
                ?: return@get call.respond(HttpStatusCode.NotFound)

            val tags = PropertyTagsDAO.getTagsByProperty(id)
            val images = PropertyImagesDAO.getImagesByProperty(id)

            val fullProperty = property.copy(tags = tags, images = images)
            call.respond(fullProperty)
        }

        // POST añadir tags a propiedad
        post("/{id}/tags") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest)

            val tagIds = call.receive<List<Long>>()
            PropiedadesService.setPropertyTags(id, tagIds)

            call.respond(HttpStatusCode.OK)
        }

        // POST añadir imagen
        post("/{id}/images") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest)

            val imageData = call.receive<PropertyImageDTO>()
            val imageId = PropiedadesService.addImage(id, imageData.url, imageData.isMain)

            call.respond(HttpStatusCode.Created, imageId)
        }
    }
}

 */