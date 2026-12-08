package com.bovorstudio.aetherstation.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TelemetryPoint(
    val sol: Int,
    val oxygen: Float,
    val water: Float,
    val food: Float,
    val morale: Float,
    val alloy: Float,
    val science: Float,
    val hull: Float,
    val crew: Int
)
