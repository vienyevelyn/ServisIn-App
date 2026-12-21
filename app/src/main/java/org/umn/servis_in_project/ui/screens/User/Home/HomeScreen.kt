package org.umn.servis_in_project.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.R
import org.umn.servis_in_project.data.model.CategoryIconMapper
import org.umn.servis_in_project.data.model.PromoVoucherData
import org.umn.servis_in_project.data.remote.dto.CategoryDto
import org.umn.servis_in_project.ui.component.MenuBar
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.mainGradientBrush
import org.umn.servis_in_project.viewmodel.Home.HomeUiState
import org.umn.servis_in_project.viewmodel.Home.HomeViewModel
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeRoute(
    onNavigateToCategory: () -> Unit = {},
    onNavigateToWorkersByCategory: (Int?) -> Unit = {},
    onNavigateToLocation: () -> Unit = {},
    onNavigateToOrder: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(context))
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
        viewModel.loadLocationName()
    }

    HomeScreen(
        uiState = uiState,
        onNavigateToCategory = onNavigateToCategory,
        onCategoryBoxClick = { category -> onNavigateToWorkersByCategory(category.categoryId) },
        onLocationClick = onNavigateToLocation,
        onNavigateToOrder = onNavigateToOrder,
        onSignOutClick = {
            viewModel.signOut(onSuccess = onNavigateToLogin)
        }
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState = HomeUiState(),
    onNavigateToCategory: () -> Unit = {},
    onCategoryBoxClick: (CategoryDto) -> Unit = {},
    onLocationClick: () -> Unit = {},
    onVoucherClick: (PromoVoucherData) -> Unit = {},
    onNavigateToOrder: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 50.dp, start = 20.dp, end = 20.dp, bottom = 96.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clickable(onClick = onLocationClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hello, ${uiState.userName}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = uiState.locationName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.secondary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = onSignOutClick,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Semua Service\nSatu Aplikasi",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToCategory),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                TextButton(onClick = onNavigateToCategory) {
                    Text(
                        text = ">",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading && uiState.categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada kategori",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                ) {
                    items(uiState.categories, key = { it.categoryId }) { category ->
                        val iconRes = CategoryIconMapper.fromName(category.name)
                        Surface(
                            modifier = Modifier
                                .width(220.dp)
                                .height(112.dp)
                                .clickable { onCategoryBoxClick(category) },
                            shape = MaterialTheme.shapes.small,
                            color = Color(0xFFE2E6E3)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
//                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = category.name,
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Promo Special",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.isLoading && uiState.promoVouchers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.promoVouchers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada promo aktif",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.promoVouchers, key = { "${it.promoId}_${it.code}" }) { promoVoucher ->
                        Surface(
                            modifier = Modifier
                                .width(260.dp)
                                .height(130.dp)
                                .clickable(enabled = false, onClick = { onVoucherClick(promoVoucher) }),
                            shape = MaterialTheme.shapes.small,
                            color = Color(0xFFE2E6E3)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = promoVoucher.imageRes),
                                    contentDescription = promoVoucher.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        MenuBar(
            onHomeClick = {},
            onOrderClick = onNavigateToOrder,
            initialSelectedTab = 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Servis_In_ProjectTheme {
        HomeScreen(
            uiState = HomeUiState(
                userName = "Vieny",
                locationName = "Gading Serpong",
                categories = listOf(
                    CategoryDto(categoryId = 1, name = "Cleaning & Pest Control"),
                    CategoryDto(categoryId = 2, name = "AC & Cooling"),
                    CategoryDto(categoryId = 3, name = "Electrician"),
                    CategoryDto(categoryId = 4, name = "Plumbing & Sanitation")
                ),
                promoVouchers = listOf(
                    PromoVoucherData(
                        promoId = 1,
                        title = "Cleaning Promo",
                        code = "CLEAN20",
                        discount = 20,
                        expiredDate = "2027-06-30 23:59:59",
                        imageRes = R.drawable.voucher1
                    ),
                    PromoVoucherData(
                        promoId = 2,
                        title = "AC Service Promo",
                        code = "COOL15",
                        discount = 15,
                        expiredDate = "2027-06-30 23:59:59",
                        imageRes = R.drawable.voucher2
                    )
                )
            )
        )
    }
}