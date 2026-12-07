package com.example.data.auth

sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState

    data class Guest(
        val ownerScope: String = GUEST_OWNER_SCOPE,
        val displayName: String = "ضيف • Guest"
    ) : SessionState

    data class Authenticated(
        val uid: String,
        val email: String,
        val displayName: String,
        val departmentNote: String = ""
    ) : SessionState {
        val ownerScope: String get() = "uid_$uid"
    }

    val isSignedInOrGuest: Boolean
        get() = this is Guest || this is Authenticated

    val isGuestMode: Boolean
        get() = this is Guest

    val activeOwnerScope: String
        get() = when (this) {
            is Authenticated -> ownerScope
            is Guest -> ownerScope
            Loading, Unauthenticated -> GUEST_OWNER_SCOPE
        }

    val activeDisplayName: String
        get() = when (this) {
            is Authenticated -> displayName
            is Guest -> displayName
            Loading, Unauthenticated -> ""
        }

    companion object {
        const val GUEST_OWNER_SCOPE = "guest_local"
    }
}
