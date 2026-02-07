package com.ProjV.firebase

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Servicio para interactuar con Firebase Authentication
 */
object FirebaseAuthService {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    /**
     * Verifica un ID Token de Firebase
     * El frontend debe enviar este token después de autenticarse con Firebase
     */
    suspend fun verifyIdToken(idToken: String): FirebaseTokenVerificationResponse {
        return try {
            val response = client.post("${FirebaseConfig.FIREBASE_AUTH_URL}/accounts:lookup") {
                parameter("key", FirebaseConfig.FIREBASE_API_KEY)
                contentType(ContentType.Application.Json)
                setBody(mapOf("idToken" to idToken))
            }

            if (response.status == HttpStatusCode.OK) {
                val body = response.body<FirebaseVerifyResponse>()
                val userInfo = body.users.firstOrNull()

                if (userInfo != null) {
                    FirebaseTokenVerificationResponse(
                        valid = true,
                        user = FirebaseUser(
                            uid = userInfo.localId,
                            email = userInfo.email,
                            name = userInfo.displayName,
                            picture = userInfo.photoUrl,
                            emailVerified = userInfo.emailVerified
                        )
                    )
                } else {
                    FirebaseTokenVerificationResponse(
                        valid = false,
                        error = "Token válido pero sin información de usuario"
                    )
                }
            } else {
                FirebaseTokenVerificationResponse(
                    valid = false,
                    error = "Token inválido o expirado"
                )
            }
        } catch (e: Exception) {
            println("❌ Error verificando token de Firebase: ${e.message}")
            FirebaseTokenVerificationResponse(
                valid = false,
                error = "Error al verificar token: ${e.message}"
            )
        }
    }

    /**
     * Cierra el cliente HTTP cuando sea necesario
     */
    fun close() {
        client.close()
    }
}

/**
 * Respuesta de la API de Firebase al verificar token
 */
@Serializable
private data class FirebaseVerifyResponse(
    val users: List<FirebaseUserInfo>
)

@Serializable
private data class FirebaseUserInfo(
    val localId: String,
    val email: String,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val emailVerified: Boolean = false
)