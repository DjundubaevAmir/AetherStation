package com.bovorstudio.aetherstation.domain.model

data class StationModule(
    val slotIndex: Int,
    val type: ModuleType,
    val level: Int = 1,
    val healthPercent: Float = 100f,
    val isPowered: Boolean = true
) {
    val isCore: Boolean get() = type == ModuleType.COMMAND_CORE
    val canUpgrade: Boolean get() = !isCore && level < MAX_LEVEL
    val needsRepair: Boolean get() = healthPercent < 99.5f

    val upgradeCostAlloy: Int
        get() = if (canUpgrade) type.upgradeCostAlloy(level) else 0

    val repairCostAlloy: Int
        get() = if (!needsRepair) 0 else ((100f - healthPercent) * 0.35f).toInt().coerceAtLeast(5)

    val effectiveFactor: Float
        get() = if (!isPowered) 0f else (healthPercent / 100f).coerceIn(0.15f, 1f)

    val crewCapacity: Int
        get() = if (isCore) {
            type.crewCapacityBonus
        } else if (isPowered && healthPercent > 20f) {
            type.crewCapacityBonus * level
        } else {
            0
        }

    companion object {
        const val MAX_LEVEL = 3
    }
}
