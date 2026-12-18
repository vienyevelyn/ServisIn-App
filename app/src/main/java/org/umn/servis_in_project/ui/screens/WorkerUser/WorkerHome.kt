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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.servis_in_project.ui.component.ActiveJobCard
import org.umn.servis_in_project.ui.component.HomeProfile
import org.umn.servis_in_project.ui.component.OrderCard
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.mainGradientBrush

private data class SampleOrder(
    val id: Int,
    val title: String,
    val price: String,
    val distance: String,
    val location: String,
    val schedule: String
)

private val sampleFilters = listOf("Today", "Need Approved", "Finished", "Cancelled")

private val sampleOrders = listOf(
    SampleOrder(
        id = 1,
        title = "Servis AC & Perbaikan",
        price = "Rp 85.000",
        distance = "2.4 km",
        location = "BSD Cluster Foresta",
        schedule = "18 Desember 2026, 16:30 (2 Jam)"
    ),
    SampleOrder(
        id = 2,
        title = "Pembersihan Kamar Mandi",
        price = "Rp 70.000",
        distance = "3.1 km",
        location = "Gading Serpong",
        schedule = "20 Desember 2026, 09:00 (1 jam)"
    )
)

@Composable
fun WorkerHomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "Budi Santoso",
    locationName: String = "Mitra Handyman & Cleaning • Tangerang Selatan",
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
                    item { EarningsCard() }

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
                                    text = "Today Schedule",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            ActiveJobCard(
                                serviceLabel = "Deep Cleaning Rumah (3 Jam)",
                                priceText = "Rp 150.000",
                                customerSummary = "Ibu Rahma • BSD City (1.8 km)",
                                scheduleText = "Hari Ini, 15:00 WIB",
                                onRouteClick = onRouteClick
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "My Order",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(sampleFilters) { label ->
                                    val selected = label == "Today"
                                    FilterChip(
                                        selected = selected,
                                        onClick = {},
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
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = 14.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    items(sampleOrders, key = { it.id }) { order ->
                        OrderCard(
                            title = order.title,
                            priceText = order.price,
                            distanceText = order.distance,
                            locationText = order.location,
                            scheduleText = order.schedule,
                            onRejectClick = { onRejectOrder(order.id) },
                            onAcceptClick = { onAcceptOrder(order.id) }
                        )
                    }
                }
            }

        }
    }
}

@Composable
private fun EarningsCard() {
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
                StatCell(label = "Upcoming", value = "4", modifier = Modifier.weight(1f))
                StatDivider()
                StatCell(label = "Approval", value = "5", modifier = Modifier.weight(1f))
                StatDivider()
                StatCell(label = "Finished", value = "0", modifier = Modifier.weight(1f))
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
        WorkerHomeScreen()
    }
}