package com.github.slavikjunior.impl.authscreen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.slavikjunior.auth.impl.R
import com.github.slavikjunior.designsystem.CoursesColors
import com.github.slavikjunior.designsystem.CoursesDimens
import com.github.slavikjunior.designsystem.CoursesShapes
import com.github.slavikjunior.designsystem.CoursesTypography

@Composable
@Preview
private fun AuthScreenContentPreview() = AuthScreenContent(
    uiState = AuthUiState.Content("sample@sample.com", password = "12312344", isLoginEnabled = true),
    onEvent = {}
)

@Composable
internal fun AuthScreen(viewModelFactory: ViewModelProvider.Factory) {
    val viewModel = viewModel<AuthViewModel>(factory = viewModelFactory)
    val uiState by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is AuthSideEffect.OpenUrl -> {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(effect.url)))
                }
                is AuthSideEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    val content = uiState as? AuthUiState.Content ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        AuthScreenContent(
            uiState = content,
            onEvent = viewModel::reduce,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding(),
        )
    }
}

@Composable
private fun AuthScreenContent(
    uiState: AuthUiState.Content,
    onEvent: (AuthUIStateEvent) -> Unit,
) {
    val noAccount = stringResource(R.string.auth_text_no_account)
    val register = stringResource(R.string.auth_text_register)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoursesColors.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = CoursesDimens.screenHorizontalPadding)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(modifier = Modifier.height(CoursesDimens.spacing64))

        Text(
            text = stringResource(R.string.auth_title),
            style = CoursesTypography.screenTitle,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(CoursesDimens.spacing32))

        AuthFieldLabel(stringResource(R.string.auth_label_email))
        Spacer(modifier = Modifier.height(CoursesDimens.spacing8))
        AuthTextField(
            value = uiState.email,
            onValueChange = { onEvent(AuthUIStateEvent.EmailChanged(it)) },
            placeholder = stringResource(R.string.auth_placeholder_email),
            keyboardType = KeyboardType.Ascii,
        )

        Spacer(modifier = Modifier.height(CoursesDimens.spacing16))

        AuthFieldLabel(stringResource(R.string.auth_label_password))
        Spacer(modifier = Modifier.height(CoursesDimens.spacing8))
        AuthTextField(
            value = uiState.password,
            onValueChange = { onEvent(AuthUIStateEvent.PasswordChanged(it)) },
            placeholder = stringResource(R.string.auth_placeholder_password),
            isPassword = true,
        )

        Spacer(modifier = Modifier.height(CoursesDimens.spacing24))

        Button(
            onClick = { onEvent(AuthUIStateEvent.LoginClicked) },
            enabled = uiState.isLoginEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(CoursesDimens.buttonHeight),
            shape = CoursesShapes.button,
            colors = ButtonDefaults.buttonColors(
                containerColor = CoursesColors.primary,
                disabledContainerColor = CoursesColors.primary.copy(alpha = 0.38f),
                contentColor = Color.White,
                disabledContentColor = Color.White.copy(alpha = 0.6f),
            ),
        ) {
            Text(
                text = stringResource(R.string.auth_btn_login),
                style = CoursesTypography.button,
            )
        }

        Spacer(modifier = Modifier.height(CoursesDimens.spacing16))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                    append(noAccount)
                }
                withStyle(SpanStyle(color = CoursesColors.placeholder, fontWeight = FontWeight.Bold)) {
                    append(register)
                }
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { onEvent(AuthUIStateEvent.RegisterClicked) },
        )

        Spacer(modifier = Modifier.height(CoursesDimens.spacing6))

        Text(
            text = stringResource(R.string.auth_text_forgot_password),
            color = CoursesColors.placeholder,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { onEvent(AuthUIStateEvent.ForgotPasswordClicked) },
        )

        Spacer(modifier = Modifier.height(CoursesDimens.spacing24))

        HorizontalDivider(color = CoursesColors.divider)

        Spacer(modifier = Modifier.height(CoursesDimens.spacing24))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CoursesDimens.spacing12),
        ) {
            SocialButton(
                modifier = Modifier.weight(1f),
                backgroundColor = CoursesColors.vk,
                onClick = { onEvent(AuthUIStateEvent.VkLoginClicked) },
            ) { VkLogo() }

            SocialButton(
                modifier = Modifier.weight(1f),
                backgroundColor = CoursesColors.ok,
                onClick = { onEvent(AuthUIStateEvent.OkLoginClicked) },
            ) { OkLogo() }
        }

        Spacer(modifier = Modifier.height(CoursesDimens.spacing32))
    }
}

@Composable
private fun AuthFieldLabel(text: String) {
    Text(
        text = text,
        color = Color.White,
        style = CoursesTypography.fieldLabel,
    )
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        shape = CoursesShapes.textField,
        placeholder = {
            Text(text = placeholder, color = CoursesColors.placeholder)
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CoursesColors.fieldBackground,
            unfocusedContainerColor = CoursesColors.fieldBackground,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = CoursesColors.primary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
    )
}

@Composable
private fun SocialButton(
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(CoursesDimens.buttonHeight),
        shape = CoursesShapes.button,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
    ) {
        icon()
    }
}

@Composable
private fun VkLogo() {
    IconButton(
        onClick = {}
    ) {
        Icon(
            painterResource(R.drawable.vk_logo),
            contentDescription = stringResource(R.string.auth_cd_vk),
            modifier = Modifier.fillMaxSize(0.8f)
        )
    }
}

@Composable
private fun OkLogo() {
    IconButton(
        onClick = {}
    ) {
        Column {
            Icon(
                painterResource(R.drawable.ok_logo_top),
                contentDescription = stringResource(R.string.auth_cd_ok),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(0.8f)
            )
            Icon(
                painterResource(R.drawable.ok_logo_bottom),
                contentDescription = stringResource(R.string.auth_cd_ok),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(0.8f)
            )
        }
    }
}
