package org.umn.servis_in_project.ui.screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.ui.components.AppButton
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.splashGradientBrush
import org.umn.servis_in_project.viewmodel.Auth.SessionViewModel
import org.umn.servis_in_project.viewmodel.Auth.WorkerLoginUiState
import org.umn.servis_in_project.viewmodel.Auth.WorkerLoginViewModel

@Composable
fun WorkerLoginRoute(
    sessionViewModel: SessionViewModel,
    onLoginSuccess: () -> Unit = {},
    onNavigatetoUser: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: WorkerLoginViewModel = viewModel(factory = WorkerLoginViewModel.factory())
) {
    WorkerLoginScreen(
        uiState = viewModel.uiState,
        onIdentifierChanged = viewModel::onIdentifierChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = {
            viewModel.login(
                onBeforeSignIn = { sessionViewModel.beginWorkerLoginVerification() },
                onVerificationFinished = { ok -> sessionViewModel.endWorkerLoginVerification(ok) },
                onSuccess = onLoginSuccess
            )
        },
        onNavigatetoUser = onNavigatetoUser,
        modifier = modifier
    )
}

@Composable
fun WorkerLoginScreen(
    uiState: WorkerLoginUiState = WorkerLoginUiState(),
    onIdentifierChanged: (String) -> Unit = {},
    onPasswordChanged: (String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    onNavigatetoUser: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashGradientBrush),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Handyman,
                contentDescription = "Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Worker Login",
                style = typography.headlineLarge.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Masuk Untuk Melanjutkan",
                style = typography.headlineSmall.copy(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .align(Alignment.BottomCenter),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to Work",
                    style = typography.headlineLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = uiState.identifier,
                    onValueChange = onIdentifierChanged,
                    enabled = !uiState.isLoading,
                    placeholder = {
                        Text(
                            text = "Masukkan Email Worker yang terdaftar",
                            style = typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    textStyle = typography.bodySmall,
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChanged,
                    enabled = !uiState.isLoading,
                    placeholder = { Text(text = "Password", style = typography.bodySmall) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    textStyle = typography.bodySmall,
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                AppButton(
                    text = if (uiState.isLoading) "Memuat..." else "Login",
                    onClick = onLoginClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onNavigatetoUser,
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "Pindah Ke Login User",
                        style = typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkerLoginScreenPreview() {
    Servis_In_ProjectTheme {
        WorkerLoginScreen()
    }
}