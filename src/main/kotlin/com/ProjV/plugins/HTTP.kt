package com.ProjV.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.http.*

fun Application.configureHTTP() {
    install(CORS) {
        // DESARROLLO: Permite Angular en localhost:4200
        //allowHost("localhost:4200", schemes = listOf("http", "https"))

        // Si necesitas acceder desde tu móvil en la red local (Radmin VPN):
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))
        allowHost("localhost:4200", schemes = listOf("http"))



        /* PRODUCCIÓN: Reemplaza con tu dominio real
        allowHost("tu-dominio.com", schemes = listOf("https"))
        */

        // Métodos HTTP permitidos
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Options)

        // Headers permitidos
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)

        // CRÍTICO: Permite envío de cookies cross-origin
        allowCredentials = true

        // Exponer headers personalizados si los usas
        exposeHeader(HttpHeaders.SetCookie)

        /*
        esta funcion asegura la conexion pero no se deve usar
        anyHost()
         */

    }
}