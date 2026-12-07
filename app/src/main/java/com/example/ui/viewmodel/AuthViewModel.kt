package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.SessionManager
import com.example.data.auth.SessionState
import com.example.data.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class AuthViewModel(
    private val sessionManager: SessionManager,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = sessionManager.sessionState

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    fun signIn(identifier: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = sessionManager.signIn(identifier, password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = null) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "تعذر تسجيل الدخول • Sign-in failed"
                        )
                    }
                }
            )
        }
    }

    fun register(name: String, email: String, password: String, departmentNote: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val wasGuest = sessionState.value is SessionState.Guest
            val result = if (wasGuest) {
                sessionManager.linkGuestAccount(name, email, password, departmentNote)
            } else {
                sessionManager.register(name, email, password, departmentNote)
            }
            result.fold(
                onSuccess = { newSession ->
                    if (wasGuest && newSession is SessionState.Authenticated) {
                        inventoryRepository.migrateGuestScopeToUser(newSession.ownerScope)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = null,
                            statusMessage = "تم إنشاء الحساب بنجاح • Account created"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "تعذر إنشاء الحساب • Registration failed"
                        )
                    }
                }
            )
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            sessionManager.continueAsGuest()
            _uiState.update { it.copy(isSubmitting = false) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            sessionManager.signOut()
        }
    }

    class Factory(
        private val sessionManager: SessionManager,
        private val inventoryRepository: InventoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(sessionManager, inventoryRepository) as T
        }
    }
}
