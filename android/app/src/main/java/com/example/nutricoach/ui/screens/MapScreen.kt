package com.example.nutricoach.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val casablanca = LatLng(33.5731, -7.5898)
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var hasLocationPermission by remember { mutableStateOf(context.hasLocationPermission()) }
    var fallbackMessage by remember { mutableStateOf("") }
    var walkingMode by remember { mutableStateOf(false) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(casablanca, 12f)
    }
    val sportPlaces = remember {
        listOf(
            HealthPlace("Salle de sport", "Musculation et cardio", LatLng(33.5883, -7.6325)),
            HealthPlace("Terrain de football", "Matchs et entraînement collectif", LatLng(33.5636, -7.6114)),
            HealthPlace("Parc pour marche", "Marche, jogging et étirements", LatLng(33.5950, -7.6180)),
            HealthPlace("Espace entraînement", "Exercices en plein air", LatLng(33.5818, -7.5969))
        )
    }
    val routePoints = remember {
        listOf(
            LatLng(33.5906, -7.6265),
            LatLng(33.5940, -7.6210),
            LatLng(33.5962, -7.6155)
        )
    }

    fun moveCamera(target: LatLng, zoom: Float = 14f) {
        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(target, zoom))
    }

    fun showCasablancaFallback() {
        userLocation = null
        fallbackMessage = "Position réelle non disponible, affichage de Casablanca."
        moveCamera(casablanca, 12f)
    }

    fun loadCurrentLocation() {
        hasLocationPermission = context.hasLocationPermission()
        if (!hasLocationPermission) {
            showCasablancaFallback()
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                val latLng = location?.let { LatLng(it.latitude, it.longitude) }
                if (latLng != null && latLng.isValidDemoLocation()) {
                    userLocation = latLng
                    fallbackMessage = ""
                    moveCamera(latLng, 15f)
                } else {
                    showCasablancaFallback()
                }
            }
            .addOnFailureListener {
                showCasablancaFallback()
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        loadCurrentLocation()
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            loadCurrentLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte santé") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = false,
                    zoomControlsEnabled = false
                )
            ) {
                userLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "Ma position",
                        snippet = "Position actuelle"
                    )
                }

                sportPlaces.forEach { place ->
                    Marker(
                        state = MarkerState(position = place.position),
                        title = place.title,
                        snippet = place.snippet
                    )
                }

                Polyline(
                    points = routePoints,
                    color = Color(0xFF2E7D32),
                    width = 8f
                )

                Marker(
                    state = MarkerState(position = routePoints.first()),
                    title = "Exemple parcours marche/course",
                    snippet = "Point de départ"
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Trouve des lieux pour marcher, courir ou t'entraîner.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!hasLocationPermission) {
                            Text(
                                text = "Autorise la localisation pour centrer la carte sur ta position.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (fallbackMessage.isNotBlank()) {
                            Text(
                                text = fallbackMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (hasLocationPermission) {
                                loadCurrentLocation()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ma position")
                    }
                    Button(
                        onClick = {
                            userLocation = null
                            fallbackMessage = ""
                            moveCamera(casablanca, 12f)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Lieux sportifs")
                    }
                }
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mode marche",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (walkingMode) "Suivi marche active" else "Parcours démo affiché",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = walkingMode,
                        onCheckedChange = {
                            walkingMode = it
                            if (it) loadCurrentLocation()
                        }
                    )
                }
            }
        }
    }
}

private data class HealthPlace(
    val title: String,
    val snippet: String,
    val position: LatLng
)

private fun LatLng.isValidDemoLocation(): Boolean {
    return !isNearGoogleplexDefault() && !isInUnitedStates()
}

private fun LatLng.isNearGoogleplexDefault(): Boolean {
    val googleplexLatitude = 37.4219999
    val googleplexLongitude = -122.0840575
    return kotlin.math.abs(latitude - googleplexLatitude) < 0.02 &&
        kotlin.math.abs(longitude - googleplexLongitude) < 0.02
}

private fun LatLng.isInUnitedStates(): Boolean {
    return latitude in 24.0..50.0 && longitude in -125.0..-66.0
}

private fun android.content.Context.hasLocationPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
}
