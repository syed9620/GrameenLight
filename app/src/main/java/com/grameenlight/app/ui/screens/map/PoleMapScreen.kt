package com.grameenlight.app.ui.screens.map

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.app.domain.model.Pole
import com.grameenlight.app.domain.model.PoleStatus
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.grameenlight.app.R

@Composable
fun PoleMapScreen(
    viewModel: PoleMapViewModel = hiltViewModel(),
    onPoleTapped: (Pole) -> Unit,
    onThemeToggle: () -> Unit
) {
    val poles by viewModel.poles.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isMapLoaded by remember { mutableStateOf(false) }

    val mapView = remember {
        MapView(context).apply {
            setMultiTouchControls(true)
            setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
            controller.setZoom(17.0)
            controller.setCenter(GeoPoint(12.8943, 77.4667)) // Kumbalgodu Center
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

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { _ ->
                isMapLoaded = true
                mapView
            },
            update = { view ->
                try {
                    view.overlays.clear()
                    
                    // Center on the first pole if we have poles but map isn't centered yet
                    if (poles.isNotEmpty()) {
                        val firstPole = poles.first()
                        // Use a smooth animation to the first pole location
                        view.controller.animateTo(GeoPoint(firstPole.lat, firstPole.lng))
                    }

                    poles.forEach { pole ->
                        val marker = Marker(view).apply {
                            position = GeoPoint(pole.lat, pole.lng)
                            title = pole.name
                            subDescription = "ID: ${pole.id}"
                            snippet = "Status: ${pole.status.name}"
                            
                            // Set icon based on status
                            val iconRes = when (pole.status) {
                                PoleStatus.WORKING -> R.drawable.ic_marker_working
                                PoleStatus.FUSED -> R.drawable.ic_marker_fused
                                PoleStatus.DAYTIME_ON -> R.drawable.ic_marker_warning
                            }
                            icon = ContextCompat.getDrawable(context, iconRes)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                            setOnMarkerClickListener { _, _ ->
                                onPoleTapped(pole)
                                true
                            }
                        }
                        view.overlays.add(marker)
                    }
                    view.invalidate()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        )

        // Loading Indicator or Empty State
        var showEmptyMessage by remember { mutableStateOf(false) }
        LaunchedEffect(poles) {
            if (poles.isEmpty()) {
                kotlinx.coroutines.delay(5000)
                if (poles.isEmpty()) showEmptyMessage = true
            } else {
                showEmptyMessage = false
            }
        }

        AnimatedVisibility(
            visible = (poles.isEmpty() || !isMapLoaded),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (showEmptyMessage) {
                        Text("No lights found in your area.", color = MaterialTheme.colorScheme.onSurface)
                        Text("Check your internet or Firebase rules.", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refresh() }) {
                            Text("Retry Sync")
                        }
                    } else {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        // Theme toggle button
        IconButton(
            onClick = onThemeToggle, 
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.LightMode, contentDescription = "Toggle Theme", tint = MaterialTheme.colorScheme.primary)
        }
    }
}
