package com.ProjV.routes
/*
fun Route.favoritosRouting() {
    route("/favorites") {

        // GET favoritos del usuario autenticado
        get {
            val session = call.sessions.get<UserSession>()
                ?: return@get call.respond(HttpStatusCode.Unauthorized)

            // Necesitas obtener el userId desde el email de la sesión
            val user = UsuariosService.buscarPorEmail(session.email)
                ?: return@get call.respond(HttpStatusCode.NotFound)

            val favorites = FavoritosService.getUserFavorites(user.id)
            call.respond(favorites)
        }

        // POST añadir a favoritos
        post("/{propertyId}") {
            val session = call.sessions.get<UserSession>()
                ?: return@post call.respond(HttpStatusCode.Unauthorized)

            val propertyId = call.parameters["propertyId"]?.toLongOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest)

            val user = UsuariosService.buscarPorEmail(session.email)
                ?: return@post call.respond(HttpStatusCode.NotFound)

            FavoritosService.addFavorite(user.id, propertyId)
            call.respond(HttpStatusCode.Created)
        }

        // DELETE quitar de favoritos
        delete("/{propertyId}") {
            val session = call.sessions.get<UserSession>()
                ?: return@delete call.respond(HttpStatusCode.Unauthorized)

            val propertyId = call.parameters["propertyId"]?.toLongOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest)

            val user = UsuariosService.buscarPorEmail(session.email)
                ?: return@delete call.respond(HttpStatusCode.NotFound)

            FavoritosService.removeFavorite(user.id, propertyId)
            call.respond(HttpStatusCode.OK)
        }
    }
}

 */