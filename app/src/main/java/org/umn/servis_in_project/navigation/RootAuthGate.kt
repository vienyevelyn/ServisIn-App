package org.umn.servis_in_project.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.viewmodel.Auth.AuthSessionState
import org.umn.servis_in_project.viewmodel.Auth.LoginViewModel
import org.umn.servis_in_project.viewmodel.Auth.SessionViewModel

@Composable
fun RootAuthGate(
    sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.factory()),
    loginViewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory()),
    loginContent: @Composable (LoginViewModel, () -> Unit) -> Unit,
    mainContent: @Composable (UserProfileDto, () -> Unit) -> Unit
) {
    val sessionState by sessionViewModel.sessionState.collectAsState()

    when (val state = sessionState) {
        AuthSessionState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        AuthSessionState.Unauthenticated -> {
            loginContent(loginViewModel) {
                sessionViewModel.refreshProfile(forceRefresh = true)
            }
        }

        is AuthSessionState.Authenticated -> {
            mainContent(state.profile) {
                sessionViewModel.signOut()
            }
        }
    }
}