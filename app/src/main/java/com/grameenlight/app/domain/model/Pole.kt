package com.grameenlight.app.domain.model

data class Pole(
    val id: String = "",
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val status: PoleStatus = PoleStatus.WORKING,
    val lastUpdated: Long = System.currentTimeMillis()
)

enum class PoleStatus {
    WORKING,
    FUSED,
    DAYTIME_ON
}
