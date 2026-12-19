package org.umn.servis_in_project.ui.screens.Location

// Handles UI
import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.ui.theme.mainGradientBrush
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_project.viewmodel.Location.LocationViewModel
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun LocationRoute(
    onBackClick: () -> Unit = {},
    onConfirmLocation: () -> Unit = {},
    locationViewModel: LocationViewModel = viewModel(
        factory = LocationViewModel.factory()
    )
) {
    val uiState by locationViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LocationScreen(
        selectedLatitude = uiState.latitude,
        selectedLongitude = uiState.longitude,
        address = uiState.address,
        isLoading = uiState.isLoading,
        locationName = uiState.locationName,

        onBackClick = onBackClick,

        onLocationSelected = { latitude, longitude ->
            locationViewModel.updateSelectedLocation(
                context = context,
                latitude = latitude,
                longitude = longitude
            )

        },

        onLocationNameChange = { name ->
            locationViewModel.updateLocationName(name)
        },

        onConfirmLocation = {
            locationViewModel.saveLocation {
                onConfirmLocation()
            }
        }
    )
}

@Composable
fun LocationScreen(
    selectedLatitude: Double? = null,
    selectedLongitude: Double? = null,
    address: String = "",
    isLoading: Boolean = false,
    locationName: String = "",
    onLocationNameChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onLocationSelected: (Double, Double) -> Unit,
    onConfirmLocation: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Prevent OSMDroid from initializing inside Android Studio Preview
    if (LocalInspectionMode.current) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Text("OpenStreetMap Preview")
        }
        return
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var locationError by remember { mutableStateOf<String?>(null) }

    val currentOnLocationSelected by rememberUpdatedState(
        onLocationSelected
    )

    // Default map position: Indonesia
    val defaultLocation = GeoPoint(-6.2088, 106.8456)

    val mapView = remember {
        Configuration.getInstance().userAgentValue =
            context.packageName

        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)

            controller.setZoom(15.0)
            controller.setCenter(defaultLocation)

            overlays.add(CopyrightOverlay(context))

            overlays.add(
                MapEventsOverlay(
                    object : MapEventsReceiver {

                        override fun singleTapConfirmedHelper(
                            point: GeoPoint
                        ): Boolean {
                            currentOnLocationSelected(
                                point.latitude,
                                point.longitude
                            )
                            return true
                        }

                        override fun longPressHelper(
                            point: GeoPoint
                        ): Boolean {
                            return false
                        }
                    }
                )
            )
        }
    }

    val getCurrentLocation = {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->

                if (location != null) {
                    val latitude = location.latitude
                    val longitude = location.longitude

                    mapView.controller.animateTo(
                        GeoPoint(latitude, longitude)
                    )

                    currentOnLocationSelected(latitude, longitude)
                    locationError = null
                } else {
                    locationError = "Unable to get your current location."
                }
            }.addOnFailureListener {
                locationError = "Failed to get your current location."
            }
        }
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getCurrentLocation()
            } else {
                locationError = "Location permission was denied."
            }
        }

    // Map lifecycle management
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    // Selected location marker
    val marker = remember(mapView) {
        Marker(mapView).apply {
            title = "Lokasi Terpilih"
            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // TOP BAR
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }

                    Column {
                        Text(
                            text = "Pilih Lokasi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Ketuk peta untuk memilih lokasi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // MAP AREA
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize(),
                    update = { map ->
                        if (
                            selectedLatitude != null &&
                            selectedLongitude != null
                        ) {
                            marker.position = GeoPoint(
                                selectedLatitude,
                                selectedLongitude
                            )

                            marker.snippet = address

                            if (!map.overlays.contains(marker)) {
                                map.overlays.add(marker)
                            }
                        } else {
                            map.overlays.remove(marker)
                        }

                        map.invalidate()
                    }
                )

                // MY LOCATION BUTTON
                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Current Location"
                    )
                    Text("My Location")
                }
            }

            // BOTTOM LOCATION INFORMATION
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Nama Lokasi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = locationName,
                            onValueChange = onLocationNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Nama Lokasi")
                            },
                            placeholder = {
                                Text("Contoh: Rumah, Kantor, Kos")
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Lokasi",
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Lokasi Terpilih",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when {
                        isLoading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.height(16.dp),
                                    strokeWidth = 2.dp
                                )

                                Text("Mencari alamat...")
                            }
                        }

                        address.isNotBlank() -> {
                            Text(
                                text = address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        selectedLatitude != null -> {
                            Text(
                                text = "Alamat tidak ditemukan. Silakan pilih lokasi lain.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        else -> {
                            Text(
                                text = "Belum ada lokasi yang dipilih",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (
                        selectedLatitude != null &&
                        selectedLongitude != null
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Lat: $selectedLatitude\nLng: $selectedLongitude",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onConfirmLocation,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedLatitude != null &&
                                selectedLongitude != null &&
                                address.isNotBlank() &&
                                !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Konfirmasi Lokasi")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LocationScreenPreview() {
    Servis_In_ProjectTheme {
        LocationScreen(
            selectedLatitude = -6.2088,
            selectedLongitude = 106.8456,
            address = "Jakarta, Indonesia",
            isLoading = false,
            onBackClick = {},
            onLocationSelected = { _, _ -> },
            onConfirmLocation = {}
        )
    }
}