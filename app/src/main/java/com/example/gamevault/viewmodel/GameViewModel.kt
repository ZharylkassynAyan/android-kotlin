package com.example.gamevault.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.getWorkshopItemsForCity
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.domain.repository.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class GameViewModel(
    private val repository: GameRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    val state: StateFlow<GameUiState> = uiState

    private val _locationUiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val locationUiState: StateFlow<LocationUiState> = _locationUiState.asStateFlow()

    private var allGames: List<Game> = emptyList()
    private var favouriteIds: Set<Int> = emptySet()
    private var searchQuery: String = ""
    private var selectedGenre: String = "All"

    init {
        Log.d("GameVault", "GameViewModel init")
        loadGames()
    }

    fun loadGames() {
        viewModelScope.launch {
            _uiState.value = GameUiState.Loading
            try {
                allGames = repository.getGames()
                updateSuccessState()
            } catch (e: Exception) {
                _uiState.value = GameUiState.Error(
                    e.message ?: "Failed to load games. Please check your network connection."
                )
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        updateSuccessState()
    }

    fun onGenreSelected(genre: String) {
        selectedGenre = genre
        updateSuccessState()
    }

    fun onFavouriteClick(gameId: Int) {
        favouriteIds = if (gameId in favouriteIds) favouriteIds - gameId else favouriteIds + gameId
        updateSuccessState()
    }

    fun onRetry() {
        loadGames()
    }

    fun getGame(id: Int): Game? = allGames.find { it.id == id }

    fun fetchLocationAndCity(context: Context) {
        val permissionCheck = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            _locationUiState.value = LocationUiState.Error("Location permission not granted")
            return
        }

        viewModelScope.launch {
            _locationUiState.value = LocationUiState.Loading
            try {
                val detectedCity = withContext(Dispatchers.IO) {
                    getLocationAndGeocode(context.applicationContext)
                }
                val finalCity = detectedCity ?: "Seattle"
                val items = getWorkshopItemsForCity(finalCity)
                _locationUiState.value = LocationUiState.Success(
                    city = finalCity,
                    workshopItems = items
                )
            } catch (e: Exception) {
                _locationUiState.value = LocationUiState.Error(
                    e.message ?: "Failed to fetch location"
                )
            }
        }
    }

    fun onPermissionDenied() {
        _locationUiState.value = LocationUiState.Error(
            "Location permission denied. Please grant approximate location permission to see popular mods near you."
        )
    }

    @Suppress("DEPRECATION", "MissingPermission")
    private suspend fun getLocationAndGeocode(context: Context): String? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        var bestLocation: Location? = null

        // 1. Try getCurrentLocation on API 30+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                bestLocation = suspendCancellableCoroutine { cont ->
                    val cancellationSignal = android.os.CancellationSignal()
                    cont.invokeOnCancellation { cancellationSignal.cancel() }
                    try {
                        locationManager.getCurrentLocation(
                            LocationManager.GPS_PROVIDER,
                            cancellationSignal,
                            context.mainExecutor
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            } catch (e: Exception) {
                Log.e("GameVault", "getCurrentLocation error", e)
            }
        }

        // 2. Try requestSingleUpdate for fresh GPS/Network fix
        if (bestLocation == null) {
            try {
                bestLocation = suspendCancellableCoroutine { cont ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            try { locationManager.removeUpdates(this) } catch (_: Exception) {}
                            if (cont.isActive) cont.resume(location)
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }
                    cont.invokeOnCancellation {
                        try { locationManager.removeUpdates(listener) } catch (_: Exception) {}
                    }

                    val provider = when {
                        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                        else -> locationManager.getProviders(true).firstOrNull()
                    }

                    if (provider != null) {
                        try {
                            locationManager.requestSingleUpdate(provider, listener, android.os.Looper.getMainLooper())
                        } catch (_: Exception) {
                            if (cont.isActive) cont.resume(null)
                        }
                    } else {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            } catch (e: Exception) {
                Log.e("GameVault", "requestSingleUpdate error", e)
            }
        }

        // 3. Fallback to freshest cached location across providers
        if (bestLocation == null) {
            for (provider in locationManager.getProviders(true)) {
                try {
                    val loc = locationManager.getLastKnownLocation(provider) ?: continue
                    if (bestLocation == null || loc.time > bestLocation.time) {
                        bestLocation = loc
                    }
                } catch (e: Exception) {
                    Log.e("GameVault", "getLastKnownLocation error", e)
                }
            }
        }

        if (bestLocation != null) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: addr.countryName
                    if (!city.isNullOrBlank()) return city
                }
            } catch (e: Exception) {
                Log.e("GameVault", "Reverse geocoding error", e)
            }
            return getCityFromCoordinates(bestLocation.latitude, bestLocation.longitude)
        }
        return null
    }

    private fun getCityFromCoordinates(lat: Double, lng: Double): String {
        if (lat in 42.0..44.5 && lng in 76.0..78.5) return "Almaty"
        if (lat in 47.0..48.5 && lng in -123.5..-121.0) return "Seattle"
        if (lat in 37.0..38.5 && lng in -123.0..-121.0) return "San Francisco"
        if (lat in 40.0..41.5 && lng in -74.5..-73.0) return "New York"
        if (lat in 51.0..52.5 && lng in -1.5..1.0) return "London"
        if (lat in 35.0..36.5 && lng in 139.0..140.5) return "Tokyo"
        if (lat in 48.0..49.2 && lng in 2.0..2.6) return "Paris"

        return "Region (${String.format(Locale.US, "%.2f", lat)}, ${String.format(Locale.US, "%.2f", lng)})"
    }

    private fun updateSuccessState() {
        val filtered = allGames.filter { game ->
            val genreOk = selectedGenre == "All" || game.genre == selectedGenre
            val searchOk = game.title.contains(searchQuery, ignoreCase = true)
            genreOk && searchOk
        }
        val favourites = allGames.filter { it.id in favouriteIds }
        val genres = listOf("All") + allGames.map { it.genre }.distinct()

        _uiState.value = GameUiState.Success(
            games = filtered,
            allGames = allGames,
            favouriteGames = favourites,
            genres = genres,
            searchQuery = searchQuery,
            selectedGenre = selectedGenre,
            favouriteIds = favouriteIds
        )
    }

    fun signOut() {
        authRepository.signOut()
    }

    override fun onCleared() {
        Log.d("GameVault", "GameViewModel onCleared")
        super.onCleared()
    }
}
