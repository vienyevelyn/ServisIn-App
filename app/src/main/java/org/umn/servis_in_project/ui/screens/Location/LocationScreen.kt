package org.umn.servis_in_project.ui.screens.Location

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.umn.servis_in_project.ui.theme.Servis_In_ProjectTheme
import org.umn.servis_in_project.viewmodel.Location.LocationViewModel
import org.umn.servis_in_project.viewmodel.Location.PlaceSearchResult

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
        locationDetail = uiState.locationDetail,
        searchQuery = uiState.searchQuery,
        searchResults = uiState.searchResults,
        isSearching = uiState.isSearching,
        errorMessage = uiState.errorMessage,
        focusRequestId = uiState.focusRequestId,
        onSearchQueryChange = { query ->
            locationViewModel.updateSearchQuery(query, context.packageName)
        },
        onSearchSubmit = { locationViewModel.searchAddress(context.packageName) },
        onSearchResultClick = locationViewModel::selectSearchResult,
        onBackClick = onBackClick,
        onLocationSelected = { latitude, longitude ->
            locationViewModel.updateSelectedLocation(
                context = context,
                latitude = latitude,
                longitude = longitude
            )
        },
        onLocationNameChange = locationViewModel::updateLocationName,
        onLocationDetailChange = locationViewModel::updateLocationDetail,
        onConfirmLocation = {
            locationViewModel.saveLocation {
                onConfirmLocation()
            }
        }
    )
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun LocationScreen(
    selectedLatitude: Double? = null,
    selectedLongitude: Double? = null,
    address: String = "",
    isLoading: Boolean = false,
    locationName: String = "",
    locationDetail: String = "",
    searchQuery: String = "",
    searchResults: List<PlaceSearchResult> = emptyList(),
    isSearching: Boolean = false,
    errorMessage: String? = null,
    focusRequestId: Int = 0,
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmit: () -> Unit = {},
    onSearchResultClick: (PlaceSearchResult) -> Unit = {},
    onLocationNameChange: (String) -> Unit = {},
    onLocationDetailChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onLocationSelected: (Double, Double) -> Unit,
    onConfirmLocation: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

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
    var lastHandledFocusId by remember { mutableIntStateOf(-1) }
    val currentOnLocationSelected by rememberUpdatedState(onLocationSelected)

    val defaultLocation = remember { GeoPoint(-6.2564, 106.6184) }

    val osmDetailedTileSource = remember {
        XYTileSource(
            "OSM-Carto-Detail",
            0,
            19,
            256,
            ".png",
            arrayOf(
                "https://tile.openstreetmap.org/",
                "https://a.tile.openstreetmap.org/",
                "https://b.tile.openstreetmap.org/",
                "https://c.tile.openstreetmap.org/"
            )
        )
    }

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName

        MapView(context).apply {
            setTileSource(osmDetailedTileSource)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            isTilesScaledToDpi = true
            minZoomLevel = 4.0
            maxZoomLevel = 19.0

            controller.setZoom(17.5)
            controller.setCenter(defaultLocation)

            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN,
                    MotionEvent.ACTION_POINTER_DOWN,
                    MotionEvent.ACTION_MOVE -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }

            overlays.add(CopyrightOverlay(context))

            overlays.add(
                MapEventsOverlay(
                    object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                            currentOnLocationSelected(point.latitude, point.longitude)
                            return true
                        }

                        override fun longPressHelper(point: GeoPoint): Boolean = false
                    }
                )
            )
        }
    }

    val marker = remember(mapView) {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
    }

    val getCurrentLocation = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    val latitude = location.latitude
                    val longitude = location.longitude
                    mapView.controller.animateTo(GeoPoint(latitude, longitude), 18.0, 600L)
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

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            getCurrentLocation()
        } else {
            locationError = "Location permission was denied."
        }
    }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // TOP HEADER + SEARCH BAR
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(3f),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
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
                                text = "Cari alamat atau ketuk peta untuk memilih lokasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Cari alamat / gedung di Indonesia...") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Hapus")
                                    }
                                }
                                if (isSearching) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.small
                    )

                    if (searchResults.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                searchResults.forEachIndexed { index, item ->
                                    Text(
                                        text = item.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSearchResultClick(item) }
                                            .padding(12.dp)
                                    )
                                    if (index < searchResults.lastIndex) {
                                        HorizontalDivider()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // MAP AREA
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .zIndex(0f)
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize(),
                    update = { map ->
                        if (selectedLatitude != null && selectedLongitude != null) {
                            val point = GeoPoint(selectedLatitude, selectedLongitude)
                            marker.position = point
                            marker.title = locationName.ifBlank { "Lokasi Terpilih" }
                            marker.snippet = address

                            if (!map.overlays.contains(marker)) {
                                map.overlays.add(marker)
                            }

                            if (focusRequestId != lastHandledFocusId && focusRequestId > 0) {
                                lastHandledFocusId = focusRequestId
                                map.controller.animateTo(point, 18.0, 650L)
                                marker.showInfoWindow()
                            }
                        } else {
                            map.overlays.remove(marker)
                        }
                        map.invalidate()
                    }
                )

                // ZOOM + / - BUTTONS
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = { mapView.controller.zoomIn() }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In")
                    }
                    SmallFloatingActionButton(
                        onClick = { mapView.controller.zoomOut() }
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
                    }
                }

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
                    Text("My Location", modifier = Modifier.padding(start = 6.dp))
                }
            }

            // BOTTOM LOCATION INFORMATION
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .zIndex(2f),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = locationName,
                        onValueChange = onLocationNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Lokasi") },
                        placeholder = { Text("Contoh: Rumah, Kantor, Kos") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = locationDetail,
                        onValueChange = onLocationDetailChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Detail Lokasi (Opsional)") },
                        placeholder = { Text("Contoh: Blok C No. 12, Pagar hijau, Lt. 2") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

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
                            text = "Alamat Tujuan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    when {
                        isLoading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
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

                    val combinedError = errorMessage ?: locationError
                    if (!combinedError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = combinedError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (selectedLatitude != null && selectedLongitude != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Lat: $selectedLatitude\nLng: $selectedLongitude",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onConfirmLocation,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedLatitude != null &&
                                selectedLongitude != null &&
                                address.isNotBlank() &&
                                locationName.isNotBlank() &&
                                !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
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
            selectedLatitude = -6.2564,
            selectedLongitude = 106.6184,
            address = "Universitas Multimedia Nusantara, Jalan Scientia Boulevard, Tangerang",
            locationName = "",
            locationDetail = "",
            isLoading = false,
            onBackClick = {},
            onLocationSelected = { _, _ -> },
            onConfirmLocation = {}
        )
    }
}