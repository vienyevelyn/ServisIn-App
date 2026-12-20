package org.umn.servis_in_project.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.umn.servis_in_project.data.model.GeocodingResult
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class NominatimService {
    private val client = OkHttpClient()

    suspend fun searchAddress(
        address: String
    ): GeocodingResult? = withContext(Dispatchers.IO) {

        val encodedAddress = URLEncoder.encode(
            address,
            StandardCharsets.UTF_8.toString()
        )

        val url = "https://nominatim.openstreetmap.org/search" +
                "?q=$encodedAddress" +
                "&format=jsonv2" +
                "&limit=1" +
                "&countrycodes=id"

        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "ServisInApp/1.0 (kiara.allysia@student.umn.ac.id)"
            )
            .header("Accept-Language", "id")
            .build()

        client.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                throw Exception("API Error: ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw Exception("Empty response")

            val results = JSONArray(responseBody)

            if (results.length() == 0) {
                return@withContext null
            }

            val result = results.getJSONObject(0)

            GeocodingResult(
                latitude = result.getString("lat").toDouble(),
                longitude = result.getString("lon").toDouble(),
                name = result.getString("name")
            )
        }
    }
}
