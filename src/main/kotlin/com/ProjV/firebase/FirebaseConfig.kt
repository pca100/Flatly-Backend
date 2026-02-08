package com.ProjV.firebase

import kotlinx.serialization.Serializable

/**
 * Configuración de Firebase
 * Estas constantes deben provenir de tu proyecto Firebase Console
 */
object FirebaseConfig {
    // Obtener de Firebase Console -> Project Settings -> Service Accounts
    const val PROJECT_ID = "flutter-chat-pca"
    const val SERVICE_ACCOUNT_JSON_PATH = "/path/to/serviceAccountKey.json"

    // Configuración OAuth 2.0 de Firebase (para Google Sign-In)
    const val GOOGLE_CLIENT_ID = "tu-client-id.apps.googleusercontent.com"
    const val GOOGLE_CLIENT_SECRET = "tu-client-secret"

    // URLs de Firebase
    const val FIREBASE_AUTH_URL = "https://identitytoolkit.googleapis.com/v1"
    const val FIREBASE_API_KEY = "REDACTED_FIREBASE_KEY"
}

/**
 * Request para verificar token de Firebase desde el frontend
 */
@Serializable
data class FirebaseTokenRequest(
    val idToken: String  // Token que envía el frontend después de autenticarse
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