package org.umn.servis_in_app.ui.screens.Worker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_app.data.model.WorkerDetail
import org.umn.servis_in_app.data.model.WorkerDetailDataSource
import org.umn.servis_in_app.ui.components.AppButton
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.components.WorkerPhotoPlaceholder
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.splashGradientBrush
import org.umn.servis_in_app.ui.theme.starGold
import org.umn.servis_in_app.ui.viewModel.WorkerProfileViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun WorkerProfileScreen(
    onBackClick: () -> Unit = {},
    onJadwalkanClick: () -> Unit = {},
    viewModel: WorkerProfileViewModel = viewModel()
) {
    WorkerProfileContent(
        worker = viewModel.worker,
        isLoading = viewModel.isLoading,
        errorMessage = viewModel.errorMessage,
        onRetry = viewModel::loadWorker,
        onBackClick = onBackClick,
        onJadwalkanClick = onJadwalkanClick
    )
}

@Composable
fun WorkerProfileContent(
    worker: WorkerDetail?,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onJadwalkanClick: () -> Unit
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
                title = "Worker Profile",
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    isLoading -> CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    errorMessage != null -> ErrorMessage(
                        message = errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    worker == null -> Text(
                        text = "Pekerja tidak ditemukan",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.align(Alignment.Center)
                    )

                    else -> ProfileBody(worker = worker, onJadwalkanClick = onJadwalkanClick)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileBody(worker: WorkerDetail, onJadwalkanClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        // TODO: pakai Coil AsyncImage(worker.photoUrl) setelah pakai Supabase
        val photoRes = worker.photoRes
        if (photoRes != null) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = worker.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxHeight(0.55f)
            )
        } else {
            WorkerPhotoPlaceholder(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
                    .size(180.dp)
                    .clip(CircleShape)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.62f)
        ) {
            // Dua kartu ini menimpa sedikit bagian atas sheet putih
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .zIndex(1f)
                    .offset(y = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(label = "Experience Year", modifier = Modifier.weight(1f)) {
                    Text(
                        text = worker.experienceYears?.let { "$it Tahun" } ?: "-",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                StatCard(label = "Rating", modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = starGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(worker.rating),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(top = 40.dp)
                    ) {
                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = formatHourlyPay(worker.hourlyPay),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        if (worker.skills.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SectionLabel("Keahlian:")
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                worker.skills.forEach { SkillChip(it) }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        SectionLabel("Deskripsi:")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = worker.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    AppButton(
                        text = "Pesan Sekarang",
                        onClick = onJadwalkanClick
                    )

                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    )
}

@Composable
private fun SkillChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.primary
            ),
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onRetry) {
            Text(
                text = "Coba lagi",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

// 50000.0 -> "Rp. 50.000 /Jam"
private fun formatHourlyPay(value: Double): String {
    val number = NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(value)
    return "Rp. $number /Jam"
}

@Preview(showBackground = true)
@Composable
fun WorkerProfileScreenPreview() {
    Servis_In_AppTheme {
        WorkerProfileContent(
            worker = WorkerDetailDataSource.sampleDetails[0],
            isLoading = false,
            errorMessage = null,
            onRetry = {},
            onBackClick = {},
            onJadwalkanClick = {}
        )
    }
}