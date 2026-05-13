package com.grameenlight.app.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.data.remote.FirebaseService
import com.grameenlight.app.domain.model.Pole
import com.grameenlight.app.domain.model.PoleStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class PoleMapViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {
    private val _poles = MutableStateFlow<List<Pole>>(emptyList())
    val poles: StateFlow<List<Pole>> = _poles.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            firebaseService.observePoles()
                .catch { e -> 
                    e.printStackTrace()
                    // If Firebase fails completely, show some mock data as fallback
                    if (_poles.value.isEmpty()) {
                        _poles.value = generateMockPoles()
                    }
                }
                .collect { fetchedPoles ->
                    if (fetchedPoles.isEmpty()) {
                        // Seed initial data and show it immediately in UI
                        val mockPoles = generateMockPoles()
                        _poles.value = mockPoles
                        seedInitialData(mockPoles)
                    } else {
                        _poles.value = fetchedPoles
                    }
                }
        }
    }

    private fun generateMockPoles(): List<Pole> {
        val centerLat = 12.8943
        val centerLng = 77.4667
        return List(30) { i ->
            val status = when (Random.nextInt(100)) {
                in 0..15 -> PoleStatus.FUSED
                in 16..25 -> PoleStatus.DAYTIME_ON
                else -> PoleStatus.WORKING
            }
            val latOffset = (Random.nextDouble() - 0.5) * 0.015
            val lngOffset = (Random.nextDouble() - 0.5) * 0.015

            Pole(
                id = "POLE_${String.format("%03d", i + 1)}",
                name = "Kumbalgodu Pole ${i + 1}",
                lat = centerLat + latOffset,
                lng = centerLng + lngOffset,
                status = status
            )
        }
    }

    private fun seedInitialData(polesToSeed: List<Pole>) {
        viewModelScope.launch {
            try {
                firebaseService.seedPoles(polesToSeed)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
