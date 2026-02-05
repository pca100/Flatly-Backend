package com.ProjV

import com.ProjV.core.ConexionDB
import com.ProjV.plugins.*
import io.ktor.server.application.Application

fun main(args: Array<String>) {
    // El main solo debe arrancar el motor
    io.ktor.server.netty.EngineMain.main(args)
}

// Esta función es el corazón de tu App en Ktor
fun Application.module() {
    try {
        println("Iniciando conexión con la base de datos desde el módulo...")
        ConexionDB.conectar()
    } catch (e: Exception) {
        // Cambiamos 'log' por 'println' para evitar errores de compilación
        println("ERROR CRÍTICO: No se pudo conectar a la DB: ${e.message}")
        e.printStackTrace()
    }

    configureSerialization() 
    configureSecurity()      
    configureRouting()       
}