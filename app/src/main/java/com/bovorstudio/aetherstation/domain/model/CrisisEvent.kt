package com.bovorstudio.aetherstation.domain.model

enum class CrisisCategory(val label: String, val accentHex: Long) {
    HAZARD("УГРОЗА ОРБИТЫ", 0xFFEF4444),
    SYSTEM("СБОЙ СИСТЕМ", 0xFFF59E0B),
    CREW("ЭКИПАЖ", 0xFF38BDF8),
    CONTACT("КОНТАКТ", 0xFF10B981),
    SCIENCE("АНОМАЛИЯ", 0xFFA78BFA)
}

data class CrisisEffect(
    val energyDelta: Float = 0f,
    val oxygenDelta: Float = 0f,
    val waterDelta: Float = 0f,
    val foodDelta: Float = 0f,
    val moraleDelta: Float = 0f,
    val alloyDelta: Float = 0f,
    val scienceDelta: Float = 0f,
    val hullDelta: Float = 0f,
    val crewDelta: Int = 0,
    val moduleDamage: Float = 0f,
    val repairAllModules: Float = 0f
)

data class CrisisChoice(
    val id: String,
    val label: String,
    val effectPreview: String,
    val requiredAlloy: Float = 0f,
    val requiredScience: Float = 0f,
    val requiredWater: Float = 0f,
    val requiredFood: Float = 0f,
    val requiredEnergy: Float = 0f,
    val effect: CrisisEffect,
    val outcomeLog: String
)

data class CrisisEvent(
    val id: String,
    val title: String,
    val category: CrisisCategory,
    val description: String,
    val minSol: Int = 2,
    val choices: List<CrisisChoice>
)
