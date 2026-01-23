package com.ProjV


import com.ProjV.core.ConexionDB
import com.ProjV.plugins.*
import io.ktor.server.application.Application
import com.ProjV.plugins.configureSecurity

fun main(args: Array<String>) {
    // 1. MODELO: Inicializamos la base de datos primero
    println("Iniciando conexión con la base de datos...")
    ConexionDB.conectar()

    // 2. CONTROLADOR: Iniciamos el motor del servidor
    io.ktor.server.netty.EngineMain.main(args)
}

// Esta función es llamada automáticamente por EngineMain

fun Application.module() {
    configureSerialization() // Traducción JSON
    configureSecurity()      // INSTALACIÓN DEL GUARDIÁN (Auth y Sesiones)
    configureRouting()       // Definición de las rutas
}
