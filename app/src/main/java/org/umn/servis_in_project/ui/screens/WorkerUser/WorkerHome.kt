package org.umn.servis_in_project.ui.screens.WorkerUser

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.ui.component.ActiveJobCard
import org.umn.servis_in_project.ui.component.HomeProfile
import org.umn.servis_in_project.ui.component.OrderCard
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.mainGradientBrush
import org.umn.servis_in_project.viewmodel.WorkerUser.WorkerHomeViewModel
import org.umn.servis_in_project.viewmodel.WorkerUser.WorkerOrderFilter
import org.umn.servis_in_project.viewmodel.WorkerUser.WorkerOrderItem

@Composable
fun WorkerHomeRoute(
    userName: String = "Worker",
    onExitClick: () -> Unit = {},
    onRouteClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: WorkerHomeViewModel = viewModel(
        factory = WorkerHomeViewModel.factory(fallbackName = userName)
    )
) {
    val state = viewModel.uiState

    WorkerHomeScreen(
        modifier = modifier,
        userName = state.workerName,
        locationName = state.locationSummary.ifBlank { "Memuat area layanan..." },
        upcomingCount = state.upcomingCount,
        approvalCount = state.approvalCount,
        finishedCount = state.finishedCount,
        todayActiveJob = state.todayActiveJob,
        selectedFilter = state.selectedFilter,
        orders = state.filteredOrders,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onRefresh = { viewModel.loadDashboard(forceRefresh = true) },
        onFilterSelected = viewModel::onFilterSelected,
        onExitClick = onExitClick,
        onRouteClick = { state.todayActiveJob?.let { onRouteClick(it.id) } },
        onRejectOrder = viewModel::rejectOrder,
        onAcceptOrder = viewModel::acceptOrder
    )
}

@Composable
fun WorkerHomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "Budi Santoso",
    locationName: String = "Mitra Handyman & Cleaning • Tangerang Selatan",
    upcomingCount: Int = 0,
    approvalCount: Int = 0,
    finishedCount: Int = 0,
    todayActiveJob: WorkerOrderItem? = null,
    selectedFilter: WorkerOrderFilter = WorkerOrderFilter.UPCOMING,
    orders: List<WorkerOrderItem> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onFilterSelected: (WorkerOrderFilter) -> Unit = {},
    onExitClick: () -> Unit = {},
    onRouteClick: () -> Unit = {},
    onRejectOrder: (Int) -> Unit = {},
    onAcceptOrder: (Int) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(mainGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            HomeProfile(
                userName = userName,
                locationName = locationName,
                onExitClick = onExitClick,
                cardHeight = 62.dp,
                avatarSize = 44.dp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                avatar = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 20.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        EarningsCard(
                            upcomingCount = upcomingCount,
                            approvalCount = approvalCount,
                            finishedCount = finishedCount
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MonitorHeart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Nearest Schedule",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            if (todayActiveJob != null) {
                                ActiveJobCard(
                                    serviceLabel = todayActiveJob.title,
                                    priceText = todayActiveJob.priceText,
                                    customerSummary = "${todayActiveJob.locationText} (${todayActiveJob.distanceText})",
                                    scheduleText = todayActiveJob.scheduleText,
                                    onRouteClick = onRouteClick
                                )
                            } else {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Tidak ada jadwal aktif hari ini",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "My Order",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(WorkerOrderFilter.entries, key = { it.name }) { filter ->
                                    val selected = filter == selectedFilter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onFilterSelected(filter) },
                                        shape = MaterialTheme.shapes.medium,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = MaterialTheme.colorScheme.primary,
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                                            }
                                        ),
                                        label = {
                                            Text(
                                                text = filter.label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = onRefresh) {
                                        Text("Coba Lagi")
                                    }
                                }
                            }
                        }
                    }

                    if (isLoading && orders.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    } else if (orders.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Belum ada pesanan pada filter ${selectedFilter.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            val isPendingApproval = order.status.equals("pending", ignoreCase = true)
                            OrderCard(
                                title = order.title,
                                priceText = order.priceText,
                                distanceText = order.distanceText,
                                locationText = order.locationText,
                                scheduleText = order.scheduleText,
                                showActionButtons = isPendingApproval,
                                onRejectClick = { onRejectOrder(order.id) },
                                onAcceptClick = { onAcceptOrder(order.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarningsCard(
    upcomingCount: Int,
    approvalCount: Int,
    finishedCount: Int
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(label = "Upcoming", value = upcomingCount.toString(), modifier = Modifier.weight(1f))
                StatDivider()
                StatCell(label = "Approval", value = approvalCount.toString(), modifier = Modifier.weight(1f))
                StatDivider()
                StatCell(label = "Finished", value = finishedCount.toString(), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun WorkerHomeScreenPreview() {
    Servis_In_ProjectTheme {
        WorkerHomeScreen(
            upcomingCount = 4,
            approvalCount = 5,
            finishedCount = 2,
            selectedFilter = WorkerOrderFilter.NEED_APPROVED,
            todayActiveJob = WorkerOrderItem(
                id = 10,
                title = "Pesanan #10",
                priceText = "Rp150.000",
                distanceText = "Di area layanan",
                locationText = "BSD Cluster Foresta",
                scheduleText = "20 Desember 2026, 15:00 - 18:00",
                status = "accepted"
            ),
            orders = listOf(
                WorkerOrderItem(
                    id = 1,
                    title = "Pesanan #1",
                    priceText = "Rp85.000",
                    distanceText = "Di area layanan",
                    locationText = "BSD Cluster Foresta",
                    scheduleText = "20 Desember 2026, 16:30 - 18:30",
                    status = "pending"
                )
            )
        )
    }
}