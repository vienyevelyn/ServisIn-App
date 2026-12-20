package org.umn.servis_in_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.remote.NominatimService

@Composable
fun NominatimTestScreen() {

    val service = remember { NominatimService() }
    val scope = rememberCoroutineScope()

    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var name by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Address Geocoding Test",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Enter your address") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = ""
                    latitude = null
                    longitude = null
                    name = ""

                    try {
                        val result = service.searchAddress(address)

                        if (result != null) {
                            latitude = result.latitude
                            longitude = result.longitude
                            name = result.name
                        } else {
                            errorMessage = "Address not found."
                        }

                    } catch (e: Exception) {
                        errorMessage = e.message ?: "Something went wrong."
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = address.isNotBlank() && !isLoading
        ) {
            Text(if (isLoading) "Searching..." else "Find Coordinates")
        }

        if (latitude != null && longitude != null) {

            HorizontalDivider()

            Text("Latitude: $latitude")
            Text("Longitude: $longitude")

            Text(
                text = "Matched Address:",
                style = MaterialTheme.typography.titleMedium
            )

            Text(name)
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Text(
            text = "© OpenStreetMap contributors",
            style = MaterialTheme.typography.bodySmall
        )
    }
}