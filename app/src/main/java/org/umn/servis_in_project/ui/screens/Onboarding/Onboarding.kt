package org.umn.servis_in_project.ui.screens.Onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.umn.servis_in_project.data.model.OnboardingDataSource
import kotlin.collections.get


@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit
) {

    var currentIndex by remember { mutableStateOf(0) }

    val pageData = OnboardingDataSource.pages[currentIndex]

    SplashScreen(
        page = pageData,
        currentPage = currentIndex,
        totalPages = OnboardingDataSource.pages.size,
        onNextClick = {
            if (currentIndex < OnboardingDataSource.pages.size - 1) {

                currentIndex++
            } else {

                onNavigateToLogin()
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}