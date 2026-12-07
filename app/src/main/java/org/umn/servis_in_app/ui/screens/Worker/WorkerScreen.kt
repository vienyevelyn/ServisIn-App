package org.umn.servis_in_app.ui.screens.Worker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_app.data.model.Worker
import org.umn.servis_in_app.data.model.WorkerDataSource
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.components.WorkerCard
import org.umn.servis_in_app.ui.components.WorkerPhotoPlaceholder
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.mainGradientBrush

/** Stateful entry point used by the NavGraph. Reads everything from [WorkerViewModel]. */
@Composable
fun WorkerScreen(
    onBackClick: () -> Unit = {},
    onWorkerClick: (workerId: String) -> Unit = {},
    onBookClick: (workerId: String) -> Unit = onWorkerClick,
    onFilterClick: () -> Unit = {},
    viewModel: WorkerViewModel = viewModel()
) {
    WorkerContent(
        workers = viewModel.filteredWorkers,
        query = viewModel.query,
        isLoading = viewModel.isLoading,
        errorMessage = viewModel.errorMessage,
        onQueryChange = viewModel::onQueryChanged,
        onRetry = viewModel::loadWorkers,
        onBackClick = onBackClick,
        onFilterClick = onFilterClick,
        onWorkerClick = onWorkerClick,
        onBookClick = onBookClick
    )
}

/** Stateless UI. Easy to preview and test because it needs no ViewModel. */
@Composable
fun WorkerContent(
    workers: List<Worker>,
    query: String,
    isLoading: Boolean,
    errorMessage: String?,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit,
    onWorkerClick: (String) -> Unit,
    onBookClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp)
        ) {
            TitlePage(
                title = "Our People",
                onClick = onBackClick,
                trailing = { FilterButton(onClick = onFilterClick) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SearchField(query = query, onQueryChange = onQueryChange)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "People Near You",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    isLoading -> CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    errorMessage != null -> MessageWithRetry(
                        message = errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    workers.isEmpty() -> Text(
                        text = "Pekerja tidak ditemukan",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    else -> WorkerList(
                        workers = workers,
                        onWorkerClick = onWorkerClick,
                        onBookClick = onBookClick
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkerList(
    workers: List<Worker>,
    onWorkerClick: (String) -> Unit,
    onBookClick: (String) -> Unit
) {
    // LazyColumn only composes the rows that are on screen, so it stays fast with
    // hundreds of workers. The stable key (id) keeps scrolling smooth when data changes.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(
            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
        )
    ) {
        items(items = workers, key = { it.id }) { worker ->
            WorkerCard(
                worker = worker,
                onCardClick = { onWorkerClick(worker.id) },
                onBookClick = { onBookClick(worker.id) },
                photo = { photoModifier ->
                    // TODO(Supabase): when photoUrl is filled, add Coil and use
                    //   AsyncImage(model = worker.photoUrl, ..., contentScale = ContentScale.Crop)
                    val res = worker.photoRes
                    if (res != null) {
                        Image(
                            painter = painterResource(id = res),
                            contentDescription = worker.name,
                            contentScale = ContentScale.Crop,
                            modifier = photoModifier
                        )
                    } else {
                        WorkerPhotoPlaceholder(photoModifier)
                    }
                }
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = "Cari Nama..",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        },
        textStyle = MaterialTheme.typography.headlineSmall,
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.primary,
            unfocusedTextColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FilterButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.medium
            )
    ) {
        Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = "Filter",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun MessageWithRetry(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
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

@Preview(showBackground = true)
@Composable
fun WorkerScreenPreview() {
    Servis_In_AppTheme {
        WorkerContent(
            workers = WorkerDataSource.sampleWorkers,
            query = "",
            isLoading = false,
            errorMessage = null,
            onQueryChange = {},
            onRetry = {},
            onBackClick = {},
            onFilterClick = {},
            onWorkerClick = {},
            onBookClick = {}
        )
    }
}
