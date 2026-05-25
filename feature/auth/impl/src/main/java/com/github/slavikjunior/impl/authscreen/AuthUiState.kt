package com.github.slavikjunior.impl.authscreen

sealed interface AuthUiState {

    data class Content(
        val email: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val isLoginEnabled: Boolean = false,
    ) : AuthUiState
}
