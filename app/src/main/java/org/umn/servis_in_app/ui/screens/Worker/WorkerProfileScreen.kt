package org.umn.servis_in_app.ui.screens.Worker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.umn.servis_in_app.R
import org.umn.servis_in_app.ui.components.AppButton
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.navigation.Screen
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.mainGradientBrush
import org.umn.servis_in_app.ui.theme.splashGradientBrush

@Composable
fun WorkerProfileScreen(
    onBackClick: () -> Unit = {},
    onJadwalkanClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(splashGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp)
        ) {
            TitlePage(
                title = "Meet Our Worker",
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.fillMaxSize()
            ){
                Image(
                    painter = painterResource(id = R.drawable.cleaner1),
                    contentDescription = "worker picture",
                    modifier = Modifier.size(355.dp)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .align(Alignment.BottomCenter),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp, vertical = 30.dp),
                        verticalArrangement = Arrangement.Top
                    ) {

                        Text(
                            "Budianto Lorem",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = Modifier.height(270.dp))

                        AppButton(
                            text = "Jadwalkan Sekarang",
                            onClick = onJadwalkanClick
                        )




                    }
                }
            }
        }
    }

}


@Preview(showBackground = true)
@Composable
fun WorkerProfileScreenPreview() {
    Servis_In_AppTheme {
        WorkerProfileScreen()
    }
}