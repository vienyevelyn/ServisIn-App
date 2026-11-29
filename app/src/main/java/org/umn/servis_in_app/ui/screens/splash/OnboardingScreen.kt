package org.umn.servis_in_app.ui.screens.splash

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.umn.servis_in_app.data.model.OnboardingDataSource

@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit
) {
    // Keep track of the current onboarding step index (0 up to pages.size - 1)
    var currentIndex by remember { mutableStateOf(0) }

    val pageData = OnboardingDataSource.pages[currentIndex]

    SplashScreen(
        page = pageData,
        currentPage = currentIndex,
        totalPages = OnboardingDataSource.pages.size,
        onNextClick = {
            if (currentIndex < OnboardingDataSource.pages.size - 1) {
                // Advance to the next page data
                currentIndex++
            } else {
                // Reached the last screen, trigger navigation to Login
                onNavigateToLogin()
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}