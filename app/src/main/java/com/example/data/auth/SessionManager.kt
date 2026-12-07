package com.example.data.auth

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SessionManager(
    private val authRepository: AuthRepository,
    scope: CoroutineScope
) {
    val sessionState: StateFlow<SessionState> = authRepository.sessionState
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = SessionState.Loading
        )

    suspend fun signIn(identifier: String, password: String): Result<SessionState> =
        authRepository.signIn(identifier, password)

    suspend fun register(
        name: String,
        email: String,
        password: String,
        departmentNote: String = ""
    ): Result<SessionState> = authRepository.register(name, email, password, departmentNote)

    suspend fun continueAsGuest(): Result<SessionState> =
        authRepository.continueAsGuest()

    suspend fun linkGuestAccount(
        name: String,
        email: String,
        password: String,
        departmentNote: String = ""
    ): Result<SessionState> = authRepository.linkGuestAccount(name, email, password, departmentNote)

    suspend fun signOut(): Result<Unit> = authRepository.signOut()
}
