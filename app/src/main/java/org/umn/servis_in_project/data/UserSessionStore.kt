package org.umn.servis_in_project.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.umn.servis_in_project.data.remote.dto.UserProfileDto

private val Context.sessionDataStore by preferencesDataStore(name = "user_session_store")

object UserSessionStore {
    private val KEY_PROFILE_JSON = stringPreferencesKey("cached_user_profile_json")
    private val KEY_HAS_LOCATION = booleanPreferencesKey("has_saved_location")
    private val KEY_LOCATION_NAME = stringPreferencesKey("cached_location_name")
    private val json = Json { ignoreUnknownKeys = true }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val ioMutex = Mutex()
    private var appContext: Context? = null

    private val _profile = MutableStateFlow<UserProfileDto?>(null)
    val profile: StateFlow<UserProfileDto?> = _profile.asStateFlow()

    private val _hasSavedLocation = MutableStateFlow<Boolean?>(null)
    val hasSavedLocation: StateFlow<Boolean?> = _hasSavedLocation.asStateFlow()

    private val _locationName = MutableStateFlow<String?>(null)
    val locationName: StateFlow<String?> = _locationName.asStateFlow()

    private val _isHydrated = MutableStateFlow(false)
    val isHydrated: StateFlow<Boolean> = _isHydrated.asStateFlow()

    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        scope.launch {
            ioMutex.withLock {
                val prefs = appContext?.sessionDataStore?.data
                    ?.catch { emit(emptyPreferences()) }
                    ?.first()

                val rawProfile = prefs?.get(KEY_PROFILE_JSON)
                if (!rawProfile.isNullOrBlank()) {
                    runCatching { json.decodeFromString<UserProfileDto>(rawProfile) }
                        .getOrNull()
                        ?.let { _profile.value = it }
                }

                _hasSavedLocation.value = prefs?.get(KEY_HAS_LOCATION)
                _locationName.value = prefs?.get(KEY_LOCATION_NAME)
                _isHydrated.value = true
            }
        }
    }

    fun update(profile: UserProfileDto?) {
        _profile.value = profile
        val ctx = appContext ?: return
        scope.launch {
            ioMutex.withLock {
                ctx.sessionDataStore.edit { prefs ->
                    if (profile == null) {
                        prefs.remove(KEY_PROFILE_JSON)
                    } else {
                        prefs[KEY_PROFILE_JSON] = json.encodeToString(profile)
                    }
                }
            }
        }
    }

    fun updateLocationCache(hasLocation: Boolean, locationName: String? = null) {
        _hasSavedLocation.value = hasLocation
        if (locationName != null) {
            _locationName.value = locationName
        }
        val ctx = appContext ?: return
        scope.launch {
            ioMutex.withLock {
                ctx.sessionDataStore.edit { prefs ->
                    prefs[KEY_HAS_LOCATION] = hasLocation
                    if (locationName != null) {
                        prefs[KEY_LOCATION_NAME] = locationName
                    }
                }
            }
        }
    }

    fun clear() {
        _profile.value = null
        _hasSavedLocation.value = null
        _locationName.value = null
        val ctx = appContext ?: return
        scope.launch {
            ioMutex.withLock {
                ctx.sessionDataStore.edit { prefs ->
                    prefs.remove(KEY_PROFILE_JSON)
                    prefs.remove(KEY_HAS_LOCATION)
                    prefs.remove(KEY_LOCATION_NAME)
                }
            }
        }
    }
}