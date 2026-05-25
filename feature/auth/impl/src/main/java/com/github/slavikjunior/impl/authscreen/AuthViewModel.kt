package com.github.slavikjunior.impl.authscreen

import androidx.lifecycle.ViewModel
import com.arttttt.nav3router.Router
import com.github.slavikjunior.api.route.CatalogRoute
import com.github.slavikjunior.auth.api.utils.isEmailValid
import com.github.slavikjunior.navigation.Route
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import com.github.slavikjunior.utils.filterCyrillic
import javax.inject.Inject

internal class AuthViewModel
@Inject constructor(
    private val router: Router<Route>,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Content())
    val uiState = _uiState.asStateFlow()

    private val _sideEffects = Channel<AuthSideEffect>(Channel.BUFFERED)
    val sideEffects: Flow<AuthSideEffect> = _sideEffects.receiveAsFlow()

    fun reduce(event: AuthUIStateEvent) {
        when (event) {
            is AuthUIStateEvent.EmailChanged -> onEmailChanged(event)
            is AuthUIStateEvent.PasswordChanged -> onPasswordChanged(event)
            AuthUIStateEvent.LoginClicked -> router.replaceCurrent(CatalogRoute)
            AuthUIStateEvent.RegisterClicked -> _sideEffects.trySend(AuthSideEffect.ShowSnackbar(MSG_IN_DEVELOPMENT))
            AuthUIStateEvent.ForgotPasswordClicked -> _sideEffects.trySend(AuthSideEffect.ShowSnackbar(MSG_IN_DEVELOPMENT))
            AuthUIStateEvent.VkLoginClicked -> _sideEffects.trySend(AuthSideEffect.OpenUrl(URL_VK))
            AuthUIStateEvent.OkLoginClicked -> _sideEffects.trySend(AuthSideEffect.OpenUrl(URL_OK))
        }
    }

    private fun onPasswordChanged(event: AuthUIStateEvent.PasswordChanged) {
        updateContent {
            copy(
                password = event.password,
                isLoginEnabled = email.isEmailValid() && event.password.isNotEmpty()
            )
        }
    }

    private fun onEmailChanged(event: AuthUIStateEvent.EmailChanged) {
        val filtered = event.email.filterCyrillic()
        updateContent { copy(email = filtered, isLoginEnabled = filtered.isEmailValid() && password.isNotEmpty()) }
    }

    private inline fun updateContent(block: AuthUiState.Content.() -> AuthUiState.Content) {
        _uiState.update { state -> if (state is AuthUiState.Content) state.block() else state }
    }

    private companion object {
        const val TAG = "AuthViewModel"
        const val MSG_IN_DEVELOPMENT = "Функционал в разработке"
        const val URL_VK = "https://vk.com/"
        const val URL_OK = "https://ok.ru/"
    }
}