package org.umn.servis_in_project.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerScreen
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerUiItem
import org.umn.servis_in_project.viewmodel.Worker.WorkerViewModel


@Composable
fun WorkerRoute(
    categoryId: Int? = null,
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
