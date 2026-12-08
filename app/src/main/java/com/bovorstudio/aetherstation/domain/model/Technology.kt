package com.bovorstudio.aetherstation.domain.model

enum class TechBranch(val title: String, val accentHex: Long) {
    ENERGY_DEFENSE("Энергетика и защита", 0xFFF59E0B),
    BIOSPHERE_CREW("Биосфера и экипаж", 0xFF10B981),
    ORBITAL_ENGINEERING("Орбитальная инженерия", 0xFFA78BFA)
}

data class Technology(
    val id: String,
    val title: String,
    val description: String,
    val effectSummary: String,
    val branch: TechBranch,
    val tier: Int,
    val scienceCost: Int,
    val prerequisiteId: String? = null
)

data class TechModifiers(
    val solarBonusMultiplier: Float = 1.0f,
    val lifeSupportPowerMultiplier: Float = 1.0f,
    val repairCostMultiplier: Float = 1.0f,
    val moduleDamageMultiplier: Float = 1.0f,
    val shieldBonusMultiplier: Float = 1.0f,
    val blocksLightHazards: Boolean = false,
    val waterOutputMultiplier: Float = 1.0f,
    val foodOutputMultiplier: Float = 1.0f,
    val farmWaterUseMultiplier: Float = 1.0f,
    val passiveMoraleBonus: Float = 0f,
    val moralePenaltyMultiplier: Float = 1.0f,
    val crewLifeSupportUseMultiplier: Float = 1.0f,
    val alloyOutputMultiplier: Float = 1.0f,
    val buildCostMultiplier: Float = 1.0f,
    val scienceOutputMultiplier: Float = 1.0f,
    val hasHyperBeacon: Boolean = false
)
