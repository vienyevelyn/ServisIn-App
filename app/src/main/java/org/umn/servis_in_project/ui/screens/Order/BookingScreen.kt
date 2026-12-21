
    package org.umn.servis_in_project.ui.screens.Order

    import android.Manifest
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
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.WindowInsets
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.heightIn
    import androidx.compose.foundation.layout.navigationBars
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.layout.windowInsetsPadding
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material3.AlertDialog
    import androidx.compose.material3.DatePicker
    import androidx.compose.material3.DatePickerDialog
    import androidx.compose.material3.DropdownMenuItem
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.ExposedDropdownMenuAnchorType
    import androidx.compose.material3.ExposedDropdownMenuBox
    import androidx.compose.material3.ExposedDropdownMenuDefaults
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.OutlinedTextFieldDefaults
    import androidx.compose.material3.SelectableDates
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.material3.rememberDatePickerState
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableLongStateOf
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.produceState
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.saveable.rememberSaveable
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.core.content.ContextCompat
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import androidx.lifecycle.viewmodel.compose.viewModel
    import androidx.navigation.NavHostController
    import androidx.navigation.compose.currentBackStackEntryAsState
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.withContext
    import org.umn.servis_in_project.data.model.BookingDraft
    import org.umn.servis_in_project.data.model.UserLocation
    import org.umn.servis_in_project.ui.components.BookingTimeBadge
    import org.umn.servis_in_project.ui.components.InsertBooking
    import org.umn.servis_in_project.ui.component.TitlePage
    import org.umn.servis_in_project.navigation.Screen
    import org.umn.servis_in_project.ui.theme.splashGradientBrush
    import org.umn.servis_in_project.viewmodel.Order.BookingViewModel
    import java.text.NumberFormat
    import java.time.Instant
    import java.time.LocalDate
    import java.time.LocalTime
    import java.time.ZoneOffset
    import java.time.format.DateTimeFormatter
    import java.util.Locale

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun BookingScreen(
        navController: NavHostController,
        workerId: Int,
        onBackClick: () -> Unit = {},
        onOrderClick: (BookingDraft) -> Unit = {}
    ) {

        val bookingViewModel: BookingViewModel = viewModel()

        // ADDRESS AND NOTES
        var address by rememberSaveable {
            mutableStateOf("")
        }

        var writtenNotes by rememberSaveable {
            mutableStateOf("")
        }

        var expanded by rememberSaveable {
            mutableStateOf(false)
        }


        var selectedLatitude by rememberSaveable {
            mutableStateOf<Double?>(null)
        }

        var selectedLongitude by rememberSaveable {
            mutableStateOf<Double?>(null)
        }

        // BOOKING VALIDATION
        var bookingInputError by rememberSaveable {
            mutableStateOf<String?>(null)
        }

        // DATE
        val todayMillis = remember {
            LocalDate.now()
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }

        var selectedDateMillis by rememberSaveable {
            mutableLongStateOf(todayMillis)
        }

        var showDatePicker by rememberSaveable {
            mutableStateOf(false)
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis,
            selectableDates = object : SelectableDates {

                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    val currentYear = LocalDate.now().year
                    return year >= currentYear
                }
            }
        )

        LaunchedEffect(showDatePicker, selectedDateMillis) {
            if (showDatePicker) {
                datePickerState.selectedDateMillis = selectedDateMillis
            }
        }

        val selectedLocalDate = remember(selectedDateMillis) {
            Instant.ofEpochMilli(selectedDateMillis)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
        }

        // DURATION AND START TIME
        var selectedDuration by rememberSaveable {
            mutableStateOf<String?>("1 Hour")
        }

        var selectedStartTime by rememberSaveable {
            mutableStateOf<String?>(null)
        }

        // WORKER AVAILABILITY
        val timeSlots by bookingViewModel.timeSlots.collectAsState()
        val isLoadingSlots by bookingViewModel.isLoadingSlots.collectAsState()
        val availabilityError by bookingViewModel.availabilityError.collectAsState()

        LaunchedEffect(workerId, selectedLocalDate, selectedDuration) {
            val durationHours = selectedDuration
                ?.substringBefore(" ")
                ?.toIntOrNull()

            if (durationHours != null) {
                bookingViewModel.loadAvailableTimeSlots(
                    workerId = workerId,
                    date = selectedLocalDate,
                    durationHours = durationHours
                )
            }
        }

        LaunchedEffect(timeSlots, isLoadingSlots) {
            if (isLoadingSlots || timeSlots.isEmpty()) return@LaunchedEffect
            val selected = selectedStartTime ?: return@LaunchedEffect
            val stillAvailable = timeSlots.any { it.startTime == selected && it.isAvailable }
            if (!stillAvailable) {
                selectedStartTime = null
            }
        }

        // WORKER HOURLY PAY
        val workerHourlyPay by bookingViewModel.workerHourlyPay
            .collectAsStateWithLifecycle()

        val isLoadingHourlyPay by bookingViewModel.isLoadingHourlyPay
            .collectAsStateWithLifecycle()

        val hourlyPayError by bookingViewModel.hourlyPayError
            .collectAsStateWithLifecycle()

        val hourlyPayContext = LocalContext.current
        LaunchedEffect(workerId) {
            bookingViewModel.loadWorkerHourlyPay(workerId, hourlyPayContext)
        }

        val recommendedFare = workerHourlyPay?.let { hourlyPay ->
            hourlyPay * (
                    selectedDuration
                        ?.substringBefore(" ")
                        ?.toIntOrNull() ?: 0
                    )
        }

        var negotiatedFare by rememberSaveable(recommendedFare) {
            mutableLongStateOf(
                recommendedFare?.toLong() ?: 0L
            )
        }

        val negotiationStep = 1000L

        // SAVED LOCATIONS AND NOMINATIM SEARCH
        val locations by bookingViewModel.locations.collectAsState()
        val isLoading by bookingViewModel.isLoading.collectAsState()
        val error by bookingViewModel.error.collectAsState()

        LaunchedEffect(Unit) {
            bookingViewModel.loadLocations(hourlyPayContext)
        }

        val searchResult by bookingViewModel.searchResult.collectAsState()
        val isSearching by bookingViewModel.isSearching.collectAsState()

        // CAMERA PHOTO URI
        val currentEntry by navController.currentBackStackEntryAsState()

        val capturedPhotoUri by currentEntry
            ?.savedStateHandle
            ?.getStateFlow<Uri?>("captured_photo", null)
            ?.collectAsState(initial = null)
            ?: remember {
                mutableStateOf<Uri?>(null)
            }

        val context = LocalContext.current

        // CONVERT PHOTO URI TO BITMAP FOR PREVIEW
        val photoBitmap by produceState<Bitmap?>(
            initialValue = null,
            key1 = capturedPhotoUri
        ) {
            value = withContext(Dispatchers.IO) {
                capturedPhotoUri?.let { uri ->
                    context.contentResolver
                        .openInputStream(uri)
                        ?.use { inputStream ->
                            BitmapFactory.decodeStream(inputStream)
                        }
                }
            }
        }

        // CAMERA PERMISSION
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

        if (showCameraPermissionDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCameraPermissionDialog = false
                },
                shape = RoundedCornerShape(20.dp),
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
                        }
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

        // MAIN SCREEN
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(splashGradientBrush)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 48.dp,
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 20.dp
                    )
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
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        val selectedDate = selectedLocalDate.format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(
                                        alpha = 0.75f
                                    ),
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
                                    color = MaterialTheme.colorScheme.secondary.copy(
                                        alpha = 0.8f
                                    )
                                )
                            )
                        }

                        if (showDatePicker) {
                            DatePickerDialog(
                                onDismissRequest = {
                                    showDatePicker = false
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            datePickerState.selectedDateMillis?.let {
                                                selectedDateMillis = it
                                            }
                                            showDatePicker = false
                                        }
                                    ) {
                                        Text("Confirm")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                DatePicker(
                                    state = datePickerState
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // DURATION
                        val duration = listOf(
                            "1 Hour",
                            "2 Hour",
                            "3 Hour",
                            "4 Hour"
                        )

                        Text(
                            text = "Duration",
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
                        Text(
                            text = "Start Time",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        when {

                            selectedDuration == null -> {
                                Text(
                                    text = "Please select a duration first.",
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            isLoadingSlots -> {
                                Text(
                                    text = "Loading available times...",
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            availabilityError != null -> {
                                Text(
                                    text = availabilityError
                                        ?: "Unable to load availability.",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            timeSlots.isEmpty() -> {
                                Text(
                                    text = "No working hours available for this date.",
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            else -> {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    timeSlots.forEach { slot ->

                                        val isToday = selectedLocalDate == LocalDate.now()

                                        val isPastTime = isToday && runCatching {
                                            !LocalTime.parse(slot.startTime).isAfter(LocalTime.now())
                                        }.getOrDefault(false)

                                        BookingTimeBadge(
                                            text = slot.startTime,
                                            modifier = Modifier.width(75.dp),
                                            isSelected = selectedStartTime == slot.startTime,
                                            isEnabled = slot.isAvailable && !isPastTime,
                                            onClick = {
                                                selectedStartTime = slot.startTime
                                                bookingInputError = null
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ADDRESS
                        Text(
                            text = "Address",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = {
                                expanded = it
                            }
                        ) {

                            OutlinedTextField(
                                value = address,
                                onValueChange = { newAddress ->

                                    address = newAddress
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
                                        ExposedDropdownMenuAnchorType.PrimaryEditable
                                    ),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = expanded
                                    )
                                },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    color = MaterialTheme.colorScheme.secondary
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor =
                                        MaterialTheme.colorScheme.surface.copy(
                                            alpha = 0.75f
                                        ),
                                    focusedContainerColor =
                                        MaterialTheme.colorScheme.surface.copy(
                                            alpha = 0.75f
                                        )
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = {
                                    expanded = false
                                },
                                modifier = Modifier
                                    .heightIn(max = 200.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(
                                            alpha = 0.75f
                                        )
                                    )
                            ) {

                                if (isSearching) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Searching Address...",
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {},
                                        enabled = false
                                    )
                                }

                                // NOMINATIM SEARCH RESULT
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

                                            selectedLatitude = result.latitude
                                            selectedLongitude = result.longitude

                                            expanded = false
                                        }
                                    )
                                }

                                // SAVED LOCATIONS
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
                                        it.name.contains(
                                            address,
                                            ignoreCase = true
                                        ) || it.address.contains(
                                            address,
                                            ignoreCase = true
                                        )
                                    }
                                    .forEach { location ->

                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = location.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )

                                                    Text(
                                                        text = location.address,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            },
                                            onClick = {
                                                address = location.address
                                                selectedLatitude = null
                                                selectedLongitude = null
                                                expanded = false
                                            }
                                        )
                                    }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // PHOTO
                        Text(
                            text = "Photo",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(
                                        alpha = 0.75f
                                    ),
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
                                    text = capturedPhotoUri?.lastPathSegment
                                        ?: "Photo selected",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                Text(
                                    text = "Add Photo",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = MaterialTheme.colorScheme.secondary.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // PRICE NEGOTIATION
                        Text(
                            text = "Price Negotiation",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        if (recommendedFare != null) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surface.copy(
                                            alpha = 0.75f
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    // DECREASE BUTTON
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(40.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primary.copy(
                                                    alpha = 0.12f
                                                ),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .clickable {
                                                negotiatedFare =
                                                    (negotiatedFare - negotiationStep)
                                                        .coerceAtLeast(0L)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "-",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    // CURRENT OFFER
                                    Text(
                                        text = "Rp. ${
                                            NumberFormat.getNumberInstance(
                                                Locale("id", "ID")
                                            ).format(negotiatedFare)
                                        }",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )

                                    // INCREASE BUTTON
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(40.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primary.copy(
                                                    alpha = 0.12f
                                                ),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .clickable {
                                                negotiatedFare += negotiationStep
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Recommended fare: Rp. ${
                                        NumberFormat.getNumberInstance(
                                            Locale("id", "ID")
                                        ).format(recommendedFare)
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                        } else {

                            Text(
                                text = if (isLoadingHourlyPay) {
                                    "Loading recommended fare..."
                                } else {
                                    hourlyPayError ?: "Worker's hourly pay is unavailable."
                                },
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // NOTES
                        Text(
                            text = "Notes",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        OutlinedTextField(
                            value = writtenNotes,
                            onValueChange = {
                                writtenNotes = it
                            },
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
                                unfocusedContainerColor =
                                    MaterialTheme.colorScheme.surface.copy(
                                        alpha = 0.75f
                                    ),
                                focusedContainerColor =
                                    MaterialTheme.colorScheme.surface.copy(
                                        alpha = 0.75f
                                    ),
                                unfocusedTextColor = MaterialTheme.colorScheme.secondary,
                                focusedTextColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // CONTINUE TO ORDER DETAIL
                InsertBooking(
                    text = "Pesan Sekarang",
                    enabled = true,
                    onClick = {
                        val durationHours = selectedDuration
                            ?.substringBefore(" ")
                            ?.toIntOrNull()

                        when {
                            selectedLocalDate.isBefore(LocalDate.now()) -> {
                                bookingInputError = "You cannot book a date in the past."
                            }
                            selectedStartTime != null &&
                                    selectedLocalDate == LocalDate.now() &&
                                    runCatching {
                                        !LocalTime.parse(selectedStartTime!!).isAfter(LocalTime.now())
                                    }.getOrDefault(false) -> {
                                bookingInputError = "You cannot book a time that has already passed."
                            }

                            selectedStartTime == null -> {
                                bookingInputError =
                                    "Please select a starting time."
                            }

                            timeSlots.none { it.startTime == selectedStartTime && it.isAvailable } -> {
                                bookingInputError =
                                    "This time slot is already booked. Please choose another time."
                            }

                            durationHours == null -> {
                                bookingInputError =
                                    "Please select a valid duration."
                            }

                            recommendedFare == null -> {
                                bookingInputError =
                                    "Worker's hourly pay is not available yet."
                            }

                            address.isBlank() -> {
                                bookingInputError =
                                    "Please enter your address."
                            }

                            else -> {

                                bookingInputError = null

                                val bookingDraft = BookingDraft(
                                    workerId = workerId,
                                    bookingDate = selectedLocalDate.toString(),
                                    startTime = selectedStartTime!!,
                                    durationHours = durationHours,
                                    negotiatedFare = negotiatedFare,
                                    address = address,
                                    latitude = selectedLatitude,
                                    longitude = selectedLongitude,
                                    notes = writtenNotes,
                                    photoUrl = null,
                                    photoUri = capturedPhotoUri?.toString()
                                )

                                onOrderClick(bookingDraft)
                            }
                        }
                    }
                )

                bookingInputError?.let { errorMessage ->
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }