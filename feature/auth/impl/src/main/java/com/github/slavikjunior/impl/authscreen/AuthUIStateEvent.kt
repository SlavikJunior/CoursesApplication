package com.github.slavikjunior.impl.authscreen

sealed interface AuthUIStateEvent {

    data class EmailChanged(val email: String) : AuthUIStateEvent
    data class PasswordChanged(val password: String) : AuthUIStateEvent
    data object LoginClicked : AuthUIStateEvent
    data object RegisterClicked : AuthUIStateEvent
    data object ForgotPasswordClicked : AuthUIStateEvent
    data object VkLoginClicked : AuthUIStateEvent
    data object OkLoginClicked : AuthUIStateEvent
}
