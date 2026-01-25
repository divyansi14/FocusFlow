package com.focusflow.focusflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusflow.focusflow.data.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val currentUser: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState

    init {
        // Check for the current user when the ViewModel is created
        _authState.value = AuthState(currentUser = repository.getCurrentUser(), isLoading = false)
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            val result = repository.signUp(email, password)
            result.onSuccess {
                _authState.value = AuthState(currentUser = it)
            }.onFailure {
                _authState.value = AuthState(error = it.message)
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            val result = repository.login(email, password)
            result.onSuccess {
                _authState.value = AuthState(currentUser = it)
            }.onFailure {
                _authState.value = AuthState(error = it.message)
            }
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = AuthState()
    }
}
