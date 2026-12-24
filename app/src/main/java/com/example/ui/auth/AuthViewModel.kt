package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AuthErrorCode
import com.example.data.AuthOutcome
import com.example.data.WasaliFormatters
import com.example.data.WasaliRepository
import com.example.data.WasaliSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN,
    SIGNUP,
    COURIER,
}

sealed interface AuthError {
    data class Resource(val resId: Int) : AuthError
    data class ServerText(val message: String) : AuthError
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val identifier: String = "",
    val courierCode: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val infoResId: Int? = null,
)

class AuthViewModel(
    private val repository: WasaliRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun switchMode(newMode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = newMode,
                error = null,
                infoResId = null,
                passwordVisible = false,
            )
        }
    }

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, error = null) }
    }

    fun onIdentifierChanged(value: String) {
        _uiState.update { it.copy(identifier = value, error = null) }
    }

    fun onCourierCodeChanged(value: String) {
        _uiState.update { it.copy(courierCode = value, error = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun submit(onAuthenticated: (WasaliSession) -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return

        when (state.mode) {
            AuthMode.LOGIN -> submitLogin(state, onAuthenticated)
            AuthMode.SIGNUP -> submitSignup(state, onAuthenticated)
            AuthMode.COURIER -> submitCourier(state, onAuthenticated)
        }
    }

    private fun submitLogin(state: AuthUiState, onAuthenticated: (WasaliSession) -> Unit) {
        val resolved = resolveEmailAndPhone(state.identifier)
        if (resolved == null) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_identifier_invalid)) }
            return
        }
        if (state.password.isBlank()) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_password_required)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoResId = null) }
            when (val outcome = repository.signInWithPassword(resolved.first, state.password)) {
                is AuthOutcome.SignedIn -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    onAuthenticated(outcome.session)
                }
                is AuthOutcome.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = mapError(outcome)) }
                }
                AuthOutcome.NeedsLoginAfterSignup -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private fun submitSignup(state: AuthUiState, onAuthenticated: (WasaliSession) -> Unit) {
        if (state.fullName.trim().length < 2) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_name_required)) }
            return
        }
        val resolved = resolveEmailAndPhone(state.identifier)
        if (resolved == null) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_identifier_invalid)) }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_password_short)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoResId = null) }
            val outcome = repository.signUpCustomer(
                fullName = state.fullName,
                email = resolved.first,
                rawPhone = resolved.second,
                password = state.password,
            )
            when (outcome) {
                is AuthOutcome.SignedIn -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    onAuthenticated(outcome.session)
                }
                AuthOutcome.NeedsLoginAfterSignup -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            mode = AuthMode.LOGIN,
                            password = "",
                            infoResId = R.string.auth_signup_check_confirm,
                        )
                    }
                }
                is AuthOutcome.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = mapError(outcome)) }
                }
            }
        }
    }

    private fun submitCourier(state: AuthUiState, onAuthenticated: (WasaliSession) -> Unit) {
        if (state.courierCode.trim().isEmpty()) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_code_required)) }
            return
        }
        if (state.password.isBlank()) {
            _uiState.update { it.copy(error = AuthError.Resource(R.string.auth_err_password_required)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoResId = null) }
            when (val outcome = repository.signInCourierByCode(state.courierCode, state.password)) {
                is AuthOutcome.SignedIn -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    onAuthenticated(outcome.session)
                }
                is AuthOutcome.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = mapError(outcome)) }
                }
                AuthOutcome.NeedsLoginAfterSignup -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    /**
     * Accepts either a valid email address OR an Egyptian phone normalized via the exact
     * Supabase contract rule (`wasaliEmail`). Returns Pair(email, rawPhone).
     */
    private fun resolveEmailAndPhone(rawInput: String): Pair<String, String>? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        return if (trimmed.contains("@")) {
            val emailRegex = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
            if (emailRegex.matches(trimmed)) trimmed.lowercase() to "" else null
        } else {
            val derived = WasaliFormatters.wasaliEmail(trimmed) ?: return null
            derived to trimmed
        }
    }

    private fun mapError(failure: AuthOutcome.Failure): AuthError = when (failure.errorCode) {
        AuthErrorCode.INVALID_CREDENTIALS -> AuthError.Resource(R.string.auth_err_invalid_creds)
        AuthErrorCode.ALREADY_REGISTERED -> AuthError.Resource(R.string.auth_err_already_registered)
        AuthErrorCode.COURIER_CODE_NOT_FOUND -> AuthError.Resource(R.string.auth_err_courier_code_not_found)
        AuthErrorCode.NETWORK -> AuthError.Resource(R.string.auth_err_network)
        AuthErrorCode.SERVER_ARABIC -> AuthError.ServerText(failure.rawMessage)
    }

    class Factory(private val repository: WasaliRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
