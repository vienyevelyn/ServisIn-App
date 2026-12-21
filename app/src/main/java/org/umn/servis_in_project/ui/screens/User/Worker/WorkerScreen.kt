package org.umn.servis_in_project.ui.screens.User.Worker

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.ui.component.TitlePage
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.mainGradientBrush
import org.umn.servis_in_project.viewmodel.Worker.WorkerViewModel
import java.util.Locale
import kotlin.math.roundToInt

data class WorkerUiItem(
    val id: Int,
    val name: String,
    val skills: List<String>,
    val rating: Float,
    val categoryId: Int? = null,
    val areaNames: List<String> = emptyList(),
    @DrawableRes val pictureRes: Int? = null
)

private val sampleWorkers = listOf(
    WorkerUiItem(1, "Budi Santoso", listOf("Cuci AC", "Isi Freon", "Bongkar Pasang"), 4.8f, areaNames = listOf("Kota Tangerang Selatan")),
    WorkerUiItem(2, "Rina Wijaya", listOf("Deep Clean", "Sanitasi"), 4.5f, areaNames = listOf("Kota Tangerang")),
    WorkerUiItem(3, "Agus Pratama", listOf("Kelistrikan", "Panel MCB", "Lampu"), 5.0f, areaNames = listOf("Kabupaten Tangerang")),
    WorkerUiItem(4, "Dian Kusuma", listOf("Pipa Bocor", "Kran & Wastafel"), 4.2f, areaNames = listOf("Kota Tangerang Selatan")),
    WorkerUiItem(5, "Hendra Saputra", listOf("Renovasi", "Keramik", "Cat Dinding"), 4.9f, areaNames = listOf("Jakarta Selatan")),
    WorkerUiItem(6, "Siti Nurhaliza", listOf("Kulkas", "Mesin Cuci"), 4.0f, areaNames = listOf("Kota Tangerang"))
)

private val StarGold = Color(0xFFFFB300)
private val StarEmpty = Color(0xFFBDBDBD)

@Composable
fun WorkerRoute(
    categoryId: Int?,
    onBackClick: () -> Unit = {},
    onWorkerClick: (WorkerUiItem) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: WorkerViewModel = viewModel(
        key = "workers_${categoryId ?: -1}",
        factory = WorkerViewModel.factory(context, categoryId)
    )
    val uiState by viewModel.uiState.collectAsState()

    WorkerScreen(
        workers = uiState.workers,
        areaLabel = uiState.activeAreaLabel,
        searchQuery = uiState.searchQuery,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRetry = viewModel::loadWorkers,
        onBackClick = onBackClick,
        onWorkerClick = onWorkerClick
    )
}

@Composable
fun WorkerScreen(
    workers: List<WorkerUiItem> = emptyList(),
    areaLabel: String? = null,
    searchQuery: String = "",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSearchQueryChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onWorkerClick: (WorkerUiItem) -> Unit = {}
) {
    val displayedWorkers = remember(workers, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            workers
        } else {
            workers.filter { worker ->
                worker.name.contains(query, ignoreCase = true) ||
                        worker.skills.any { it.contains(query, ignoreCase = true) } ||
                        worker.areaNames.any { it.contains(query, ignoreCase = true) }
            }
        }
    }

    val isOfflineCacheBanner = errorMessage == "MODE_OFFLINE"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            TitlePage(
                title = "Meet Our Worker",
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            SearchBarBox(
                query = searchQuery,
                onQueryChange = onSearchQueryChange
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (areaLabel.isNullOrBlank()) {
                    "People Near You"
                } else {
                    "People Near You · $areaLabel"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading && displayedWorkers.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                errorMessage != null && !isOfflineCacheBanner && displayedWorkers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                displayedWorkers.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "Belum ada worker tersedia di area Anda."
                            } else {
                                "Worker \"$searchQuery\" tidak ditemukan."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                        )
                    }
                }

                else -> {
                    if (isOfflineCacheBanner) {
                        Text(
                            text = "Mode offline — menampilkan data tersimpan",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(displayedWorkers, key = { it.id }) { worker ->
                            WorkerCardItem(
                                worker = worker,
                                onProfileClick = { onWorkerClick(worker) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBarBox(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Cari Nama..",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.primary
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus pencarian",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkerCardItem(
    worker: WorkerUiItem,
    onProfileClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onProfileClick),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkerAvatar(
                name = worker.name,
                pictureRes = worker.pictureRes
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = worker.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                StarRatingRow(rating = worker.rating)

                Spacer(modifier = Modifier.height(6.dp))

                SkillPillRow(skills = worker.skills)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onProfileClick,
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Lihat Profil ${worker.name}",
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun SkillPillRow(skills: List<String>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(skills) { skill ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ) {
                Text(
                    text = skill,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun WorkerAvatar(
    name: String,
    @DrawableRes pictureRes: Int?
) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        if (pictureRes != null) {
            Image(
                painter = painterResource(id = pictureRes),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = name,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun StarRatingRow(
    rating: Float,
    maxStars: Int = 5
) {
    val filledCount = rating.roundToInt().coerceIn(0, maxStars)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (starIndex in 1..maxStars) {
            val isFilled = starIndex <= filledCount
            Icon(
                imageVector = if (isFilled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (isFilled) StarGold else StarEmpty,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(modifier = Modifier.width(5.dp))

        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.secondary
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WorkerScreenPreview() {
    Servis_In_ProjectTheme {
        var query by remember { mutableStateOf("") }
        WorkerScreen(
            workers = sampleWorkers,
            areaLabel = "Kota Tangerang Selatan",
            searchQuery = query,
            onSearchQueryChange = { query = it }
        )
    }
}