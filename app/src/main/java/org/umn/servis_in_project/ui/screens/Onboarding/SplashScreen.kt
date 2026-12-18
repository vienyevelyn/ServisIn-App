package org.umn.servis_in_project.ui.screens.Onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.umn.servis_in_project.ui.component.SplashBottomCard
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.splashGradientBrush
import org.umn.servis_in_project.R
import org.umn.servis_in_project.data.model.OnboardingDataSource
import org.umn.servis_in_project.data.model.OnboardingPageData

@Composable
fun SplashScreen(
    page: OnboardingPageData,
    currentPage: Int,
    totalPages: Int,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashGradientBrush),
        contentAlignment = Alignment.TopStart
    ){
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 35.dp, start = 28.dp),
        ){
            Image(
                painter = painterResource(R.drawable.logo1),
                contentDescription = "Servis.In Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(100.dp).width(160.dp)
            )
        }

        Image(
            painter = painterResource(id = page.imageRes),
            contentDescription = "Onboarding Illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        )

        SplashBottomCard(
            title = page.title,
            subtitle = page.subtitle,
            onNextClick = onNextClick,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .align(Alignment.BottomCenter)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    Servis_In_ProjectTheme {
        SplashScreen(
            page = OnboardingDataSource.pages[0],
            currentPage = 0,
            totalPages = OnboardingDataSource.pages.size,
            onNextClick = {}
        )
    }
}