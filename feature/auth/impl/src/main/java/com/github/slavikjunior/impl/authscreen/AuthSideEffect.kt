package com.github.slavikjunior.impl.authscreen

sealed interface AuthSideEffect {
    data class OpenUrl(val url: String) : AuthSideEffect
    data class ShowSnackbar(val message: String) : AuthSideEffect
}
