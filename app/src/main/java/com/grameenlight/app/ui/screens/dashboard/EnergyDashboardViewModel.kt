package com.grameenlight.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class EnergyDashboardViewModel @Inject constructor() : ViewModel() {
    
    // Using mock data for Energy Savings (kWh) over the last 7 days
    private val _energyData = MutableStateFlow<List<Float>>(emptyList())
    val energyData: StateFlow<List<Float>> = _energyData.asStateFlow()

    private val _totalSaved = MutableStateFlow(0f)
    val totalSaved: StateFlow<Float> = _totalSaved.asStateFlow()

    init {
        val mockData = List(7) { Random.nextFloat() * 50f + 10f } // 10 to 60 kWh saved per day
        _energyData.value = mockData
        _totalSaved.value = mockData.sum()
    }
}
