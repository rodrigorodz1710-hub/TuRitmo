package com.example.turitmo.ui.screens.register

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turitmo.R
import com.example.turitmo.ui.components.RitmoLogoSquare
import com.example.turitmo.ui.components.RitmoPrimaryButton
import com.example.turitmo.ui.components.RitmoSecondaryButton
import com.example.turitmo.ui.components.RitmoTextField
import com.example.turitmo.ui.theme.BgGeneral
import com.example.turitmo.ui.theme.ErrorRed
import com.example.turitmo.ui.theme.TextPrimary
import com.example.turitmo.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isRegisterSuccess) {
        if (state.isRegisterSuccess) {
            Toast.makeText(context, state.successMessage ?: "Registro completado", Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgGeneral)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // Logo square & app name
                RitmoLogoSquare(size = 72.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Titles
                Text(
                    text = stringResource(R.string.register_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.register_subtitle),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Email field
                RitmoTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = stringResource(R.string.label_email),
                    placeholder = stringResource(R.string.placeholder_email),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    errorText = state.emailError
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Password field with helper text
                RitmoTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChanged,
                    label = stringResource(R.string.label_password),
                    placeholder = stringResource(R.string.placeholder_password),
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    helperText = stringResource(R.string.password_hint),
                    errorText = state.passwordError
                )

                if (state.authError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.authError!!,
                        color = ErrorRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Accept Button
                RitmoPrimaryButton(
                    text = stringResource(R.string.btn_accept),
                    onClick = viewModel::register,
                    isLoading = state.isLoading
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Redirect to Login
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.prompt_already_account),
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
                RitmoSecondaryButton(
                    text = stringResource(R.string.btn_goto_login),
                    onClick = onNavigateToLogin
                )
            }

            // Footer
            Text(
                text = stringResource(R.string.app_tagline),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}