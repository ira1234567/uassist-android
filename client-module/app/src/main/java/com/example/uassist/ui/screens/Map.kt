package com.example.uassist.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.uassist.R
import com.example.uassist.data.local.entities.Places
import com.example.uassist.ui.screens.routes.LocalNavController
import com.example.uassist.ui.theme.DeepBlack
import com.example.uassist.ui.views.MapViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay


@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    type: String,
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val state by viewModel.state.collectAsState()

    var selectedPlace by remember { mutableStateOf<Places?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        viewModel.loadHomePlaces(type)
    }

    val markersFolder = remember { FolderOverlay() }
    val mapView = rememberMapView(context, markersFolder)


    val lastPlaceIds = remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(state.places) {
        val newIds = state.places.map { "${it.lat}_${it.lng}" }.toSet()
        if (newIds == lastPlaceIds.value) return@LaunchedEffect
        lastPlaceIds.value = newIds

        markersFolder.items.clear()
        val icon = ContextCompat.getDrawable(context, R.drawable.marker)

        state.places.forEach { place ->
            markersFolder.add(Marker(mapView).apply {
                position = GeoPoint(place.lat, place.lng)
                title = place.name
                this.icon = icon
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    selectedPlace = place
                    showSheet = true
                    true
                }
            })
        }
        mapView.postInvalidate()
    }

    // ── Центрування — тільки один раз коли прийшло місто + місця разом ──
    var hasCentered by remember { mutableStateOf(false) }
    LaunchedEffect(state.selectedCity, state.places) {
        if (hasCentered) return@LaunchedEffect
        // Чекаємо поки є і місто і місця — тоді центруємо без дьоргання
        if (state.selectedCity != null && state.places.isNotEmpty()) {
                mapView.controller.setZoom(13.0)
                mapView.controller.setCenter(GeoPoint(state.selectedCity!!.lat, state.selectedCity!!.lng))
            hasCentered = true
        }
    }

    // ── GPS ────────────────────────────────────
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.all { it }) {
            scope.launch {
                if (hasLocationPermission(context)) {
                    flyToMyLocation(context, fusedClient, mapView, viewModel, type)
                }
            }
        } else {
            Toast.makeText(context, "Потрібен дозвіл на геолокацію", Toast.LENGTH_SHORT).show()
        }
    }

    // ── UI ─────────────────────────────────────
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (hasLocationPermission(context)) {
                        scope.launch {
                            flyToMyLocation(context, fusedClient, mapView, viewModel, type)
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                containerColor = DeepBlack,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Navigation, contentDescription = "Знайти мене")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Карта — factory тільки, update порожній
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { mapView }
            )

            // Кнопка назад
            BackButton(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp, start = 20.dp),
                onClick = { navController.popBackStack() }
            )

            // Лоадер
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = DeepBlack
                )
            }

            // Помилка
            state.errorMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 72.dp, start = 16.dp, end = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Red.copy(alpha = 0.9f),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Шторка
        if (showSheet && selectedPlace != null) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) },
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                PlaceInfoSheetContent(place = selectedPlace!!)
            }
        }
    }
}

// ─────────────────────────────────────────────
// MapView з lifecycle — винесено окремо
// ─────────────────────────────────────────────
@Composable
fun rememberMapView(context: Context, markersFolder: FolderOverlay): MapView {
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setTilesScaledToDpi(true)
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            setScrollableAreaLimitLatitude(85.0, -85.0, 0)
            minZoomLevel = 5.0
            maxZoomLevel = 20.0
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.ALWAYS)

            controller.setZoom(13.0)
            overlays.add(
                MyLocationNewOverlay(GpsMyLocationProvider(context), this).apply {
                    enableMyLocation()
                }
            )
            overlays.add(markersFolder)
        }
    }

    DisposableEffect(lifecycleOwner) {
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

    return mapView
}

// ─────────────────────────────────────────────
// UI компоненти
// ─────────────────────────────────────────────
@Composable
private fun BackButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .shadow(elevation = 8.dp, shape = CircleShape)
            .background(Color.White, CircleShape)
            .size(48.dp)
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Назад",
            tint = DeepBlack
        )
    }
}

@Composable
fun PlaceInfoSheetContent(place: Places) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            text = place.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = place.address,
            color = Color.Gray,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                val uri = Uri.parse("google.navigation:q=${place.lat},${place.lng}")
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepBlack),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                Icons.Default.Navigation,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Прокласти маршрут",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ─────────────────────────────────────────────
// Хелпери
// ─────────────────────────────────────────────
private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
private suspend fun flyToMyLocation(
    context: Context,
    fusedClient: FusedLocationProviderClient,
    mapView: MapView,
    viewModel: MapViewModel,
    type: String
) {
    if (!hasLocationPermission(context)) return
    try {
        val loc = fusedClient.lastLocation.await()
        if (loc != null) {
            mapView.controller.animateTo(GeoPoint(loc.latitude, loc.longitude))
            mapView.controller.setZoom(16.0)
            viewModel.loadPlacesByGps(loc.latitude, loc.longitude, type)
        } else {
            Toast.makeText(context, "Увімкніть GPS", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Помилка пошуку", Toast.LENGTH_SHORT).show()
    }
}