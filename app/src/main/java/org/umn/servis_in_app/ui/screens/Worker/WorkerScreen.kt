package org.umn.servis_in_app.ui.screens.Worker

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.umn.servis_in_app.ui.components.SearchBarBox
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.mainGradientBrush
import org.umn.servis_in_app.ui.components.WorkerCard

data class WorkerUiItem(
    val id: Int,
    val name: String,
    val skills: List<String>,
    val rating: Float,
    val categoryId: Int? = null,
    @DrawableRes val pictureRes: Int? = null
)
private val sampleWorkers = listOf(
    WorkerUiItem(1, "Budi Santoso", listOf("Cuci AC", "Isi Freon", "Bongkar Pasang"), 4.8f),
    WorkerUiItem(2, "Rina Wijaya", listOf("Deep Clean", "Sanitasi"), 4.5f),
    WorkerUiItem(3, "Agus Pratama", listOf("Kelistrikan", "Panel MCB", "Lampu"), 5.0f),
    WorkerUiItem(4, "Dian Kusuma", listOf("Pipa Bocor", "Kran & Wastafel"), 4.2f),
    WorkerUiItem(5, "Hendra Saputra", listOf("Renovasi", "Keramik", "Cat Dinding"), 4.9f),
    WorkerUiItem(6, "Siti Nurhaliza", listOf("Kulkas", "Mesin Cuci"), 4.0f)
)

@Composable
fun WorkerScreen(
    workers: List<WorkerUiItem> = sampleWorkers,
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
                        worker.skills.any { it.contains(query, ignoreCase = true) }
            }
        }
    }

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
                text = "People Near You",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                errorMessage != null -> {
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
                                "Belum ada worker tersedia."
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
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(displayedWorkers, key = { it.id }) { worker ->
                            WorkerCard(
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

@Preview(showBackground = true)
@Composable
fun WorkerScreenPreview() {
    Servis_In_AppTheme {
        var query by remember { mutableStateOf("") }
        WorkerScreen(
            searchQuery = query,
            onSearchQueryChange = { query = it }
        )
    }
}