package com.ims.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateTo: String? = null  // "TEACHER" | "STUDENT" on success
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String)    { _uiState.update { it.copy(email = v, error = null) } }
    fun onPasswordChange(v: String) { _uiState.update { it.copy(password = v, error = null) } }

    fun login() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val user = repo.login(_uiState.value.email, _uiState.value.password)
            if (user == null) {
                _uiState.update { it.copy(isLoading = false, error = "Invalid credentials") }
            } else {
                _uiState.update { it.copy(isLoading = false, navigateTo = user.role) }
            }
        }
    }

    fun clearNavigation() { _uiState.update { it.copy(navigateTo = null) } }
}
