package com.ProjV.firebase

import kotlinx.serialization.Serializable

/**
 * Configuración de Firebase
 * IMPORTANTE: Reemplaza estos valores con los de tu proyecto Firebase
 */
object FirebaseConfig {
    // Obtener de Firebase Console -> Project Settings -> General -> Web API Key
    const val FIREBASE_API_KEY = "REDACTED_FIREBASE_KEY"

    // Tu Project ID de Firebase
    const val PROJECT_ID = "flutter-chat-pca"

    // URL base de Firebase Authentication REST API
    const val FIREBASE_AUTH_URL = "https://identitytoolkit.googleapis.com/v1"
}

/**
 * Request para verificar token de Firebase desde el frontend
 */
@Serializable
data class FirebaseTokenRequest(
    val idToken: String
)

/**
 * Datos del usuario extraídos del token de Firebase
 */
@Serializable
data class FirebaseUser(
    val uid: String,
    val email: String,
    val name: String? = null,
    val picture: String? = null,
    val emailVerified: Boolean = false
)

/**
 * Response de verificación de token de Firebase
 */
@Serializable
data class FirebaseTokenVerificationResponse(
    val valid: Boolean,
    val user: FirebaseUser? = null,
    val error: String? = null
)