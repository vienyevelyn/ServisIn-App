package org.umn.servis_in_app.ui.screens.order

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_app.ui.components.AppButton
import org.umn.servis_in_app.ui.components.BookingTimeBadge
import org.umn.servis_in_app.ui.components.TitlePage
import org.umn.servis_in_app.ui.navigation.Screen
import org.umn.servis_in_app.ui.theme.splashGradientBrush
import android.Manifest
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.servis_in_app.data.model.UserLocation
import org.umn.servis_in_app.ui.viewModel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavHostController,
    onBackClick: () -> Unit = {},
    onOrderClick: () -> Unit = {}
) {
    // GPS stuff
    val bookingViewModel: BookingViewModel = viewModel()
    val locations by bookingViewModel.locations.collectAsState()
    val isLoading by bookingViewModel.isLoading.collectAsState()
    val error by bookingViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        bookingViewModel.loadLocations()
    }

    val searchResult by bookingViewModel.searchResult.collectAsState()
    val isSearching by bookingViewModel.isSearching.collectAsState()

    // retrieve photo uri
    val currentEntry by navController.currentBackStackEntryAsState()

    val capturedPhotoUri by currentEntry
        ?.savedStateHandle
        ?.getStateFlow<Uri?>("captured_photo", null)
        ?.collectAsState(initial = null)
        ?: remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current

    val photoBitmap by produceState<Bitmap?> (
        initialValue = null,
        key1 = capturedPhotoUri
    ) {
        value = withContext(Dispatchers.IO) {
            capturedPhotoUri?.let { uri ->
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                }
            }
        }
    }

    var showCameraPermissionDialog by remember {
        mutableStateOf(false)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            navController.navigate(Screen.Camera.route)
        }
    }

    // pop up permission
        if (showCameraPermissionDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCameraPermissionDialog = false
                },
                shape= RoundedCornerShape(20.dp),
                title = {
                    Text(
                        "Camera Permission",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    )
                },
                text = {
                    Text(
                        "Servisin needs access to your camera so you can take a photo for your booking.",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCameraPermissionDialog = false
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        },
                        modifier = Modifier
                    ) {
                        Text("Continue")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCameraPermissionDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(splashGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            TitlePage(
                title = "Booking Plan",
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                item {
                    // DATE
                    Text(
                        text = "Date",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,

                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    var showDatePicker by remember {
                        mutableStateOf(false)
                    }

                    val datePickerState = rememberDatePickerState()

                    val selectedDate = datePickerState.selectedDateMillis?.let {
                        java.text.SimpleDateFormat(
                            "dd/MM/yyyy",
                            java.util.Locale.getDefault()
                        ).format(java.util.Date(it))
                    } ?: "Select Date"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                                MaterialTheme.shapes.small
                            )
                            .clickable {
                                showDatePicker = true
                            }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = selectedDate,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                            )
                        )
                    }

                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showDatePicker = false
                                    }
                                ) { Text("Confirm") }
                            },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            DatePicker(
                                state = datePickerState,
                                showModeToggle = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // DURATION
                    var selectedDuration by remember {
                        mutableStateOf<String?>(null)
                    }
                    val duration = listOf(
                        "1 Hour",
                        "2 Hour",
                        "3 Hour",
                        "4 Hour",
                    )

                    Text(
                        "Duration",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        duration.forEach { time ->
                            BookingTimeBadge(
                                text = time,
                                modifier = Modifier.weight(1f),
                                isSelected = selectedDuration == time,
                                onClick = {
                                    selectedDuration = time
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // START TIME
                    // temporary
                    var selectedStartTime by remember {
                        mutableStateOf<String?>(null)
                    }
                    val timeAvailable = listOf(
                        "08:00",
                        "09:00",
                        "10:00",
                        "11:00",
                        "12:00",
                        "13:00",
                        "14:00",
                        "15:00"
                    )

                    Text(
                        "Start Time",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        timeAvailable.forEach { time ->
                            BookingTimeBadge(
                                text = time,
                                modifier = Modifier.weight(1f),
                                isSelected = selectedStartTime == time,
                                onClick = {
                                    selectedStartTime = time
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // ADDRESS
                    var address by remember { mutableStateOf("") }
                    var expanded by remember { mutableStateOf(false) }
                    var selectedLocation by remember { mutableStateOf<UserLocation?>(null) }
                    var selectedLatitude by remember { mutableStateOf<Double?>(null) }
                    var selectedLongitude by remember { mutableStateOf<Double?>(null) }

                    Text(
                        text = "Address",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { newAddress ->
                                address = newAddress
                                selectedLocation = null
                                selectedLatitude = null
                                selectedLongitude = null
                                expanded = true

                                bookingViewModel.searchAddress(newAddress)
                            },
                            placeholder = {
                                Text(
                                    text = "Enter your address",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
                                    ExposedDropdownMenuAnchorType.PrimaryEditable,
                                ),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            shape = MaterialTheme.shapes.small,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.secondary
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .heightIn(max = 200.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                                )
                        ) {
                            if (isSearching) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Searching Address...",
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                            }

                            // search result nominatim
                            searchResult?.let { result ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                "Search result",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            Text(
                                                result.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    },
                                    onClick = {
                                        address = result.name

                                        selectedLocation = null
                                        selectedLatitude = result.latitude
                                        selectedLongitude = result.longitude

                                        expanded = false
                                    }
                                )
                            }

                            if (locations.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Saved Locations",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                            }

                            locations
                                .filter {
                                    it.name.contains(address, ignoreCase = true) ||
                                            it.address.contains(address, ignoreCase = true)
                                }
                                .forEach { location ->

                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = location.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )

                                                Text(
                                                    text = location.address,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedLocation = location
                                            address = location.address
                                            expanded = false
                                        }
                                    )
                                }
                        }
                    }


                    // PHOTO
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Photo",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,

                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                                MaterialTheme.shapes.small
                            )
                            .clickable {
                                val permissionGranted =
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED

                                if (permissionGranted) {
                                    navController.navigate(Screen.Camera.route)
                                } else {
                                    showCameraPermissionDialog = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBitmap != null) {
                            Text(
                                text = capturedPhotoUri?.lastPathSegment ?: "Photo selected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        else {
                            Text(
                                text = "Add Photo",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }

                    // NOTES
                    Spacer(modifier = Modifier.height(14.dp))

                    var writtenNotes by remember {
                        mutableStateOf("")
                    }

                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,

                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    OutlinedTextField(
                        value = writtenNotes,
                        onValueChange = { writtenNotes = it },
                        placeholder = {
                            Text(
                                text = "Add notes",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        shape = MaterialTheme.shapes.small,
                        textStyle = MaterialTheme.typography.headlineSmall,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),

                            unfocusedTextColor = MaterialTheme.colorScheme.secondary,
                            focusedTextColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AppButton(
                text = "Pesan Sekarang",
                onClick = onOrderClick
            )
        }
    }
}