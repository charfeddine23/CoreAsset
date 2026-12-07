package com.example.data.auth

import kotlinx.coroutines.flow.Flow

/**
 * Authentication boundary designed for offline-first local/guest auth today
 * and seamless FirebaseAuthRepository swap (Email/Password or Google Sign-In) later.
 */
interface AuthRepository {
    val sessionState: Flow<SessionState>

    suspend fun signIn(identifier: String, password: String): Result<SessionState>

    suspend fun register(
        name: String,
        email: String,
        password: String,
        departmentNote: String = ""
    ): Result<SessionState>

    suspend fun continueAsGuest(): Result<SessionState>

    suspend fun linkGuestAccount(
        name: String,
        email: String,
        password: String,
        departmentNote: String = ""
    ): Result<SessionState>

    suspend fun signOut(): Result<Unit>
}
