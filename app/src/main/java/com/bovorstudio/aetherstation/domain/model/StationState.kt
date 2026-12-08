package com.bovorstudio.aetherstation.domain.model

enum class GameStatus {
    ACTIVE,
    VICTORY,
    DEFEAT_OXYGEN,
    DEFEAT_MORALE,
    DEFEAT_HULL
}

enum class LogSeverity {
    INFO,
    SUCCESS,
    WARNING,
    CRITICAL
}

data class LogEntry(
    val sol: Int,
    val severity: LogSeverity,
    val message: String
)

data class ResourceDelta(
    val energyNet: Float = 0f,
    val energyGenerated: Float = 0f,
    val energyConsumed: Float = 0f,
    val oxygenDelta: Float = 0f,
    val waterDelta: Float = 0f,
    val foodDelta: Float = 0f,
    val moraleDelta: Float = 0f,
    val alloyDelta: Float = 0f,
    val scienceDelta: Float = 0f,
    val hullDelta: Float = 0f
)

data class StationState(
    val scenario: Scenario,
    val stationName: String,
    val currentSol: Int = 1,
    val crewCount: Int,
    val crewCapacity: Int,
    val energyStorage: Float,
    val maxEnergyStorage: Float = 120f,
    val oxygen: Float,
    val water: Float,
    val food: Float,
    val morale: Float,
    val alloy: Float,
    val science: Float,
    val hullIntegrity: Float = 100f,
    val zeroOxygenStreak: Int = 0,
    val zeroMoraleStreak: Int = 0,
    val modules: List<StationModule>,
    val researchedTechIds: Set<String> = emptySet(),
    val telemetry: List<TelemetryPoint> = emptyList(),
    val activeCrisis: CrisisEvent? = null,
    val seenCrisisIds: Set<String> = emptySet(),
    val crisesResolved: Int = 0,
    val deltas: ResourceDelta = ResourceDelta(),
    val logs: List<LogEntry> = emptyList(),
    val status: GameStatus = GameStatus.ACTIVE
) {
    fun moduleAt(slotIndex: Int): StationModule? = modules.find { it.slotIndex == slotIndex }

    fun isSlotUnlocked(slotIndex: Int): Boolean {
        if (slotIndex == 0) return true
        if (slotIndex in 1..6) return true
        val parentSlots = StationTopology.parentSlotsOf(slotIndex)
        return parentSlots.any { parent -> moduleAt(parent) != null }
    }
}

object StationTopology {
    const val TOTAL_SLOTS = 13

    data class SlotNode(
        val index: Int,
        val ring: Int,
        val angleDegrees: Float,
        val normalizedRadius: Float
    )

    val nodes: List<SlotNode> = buildList {
        add(SlotNode(index = 0, ring = 0, angleDegrees = 0f, normalizedRadius = 0f))
        for (i in 0 until 6) {
            add(
                SlotNode(
                    index = i + 1,
                    ring = 1,
                    angleDegrees = -90f + i * 60f,
                    normalizedRadius = 0.44f
                )
            )
        }
        for (i in 0 until 6) {
            add(
                SlotNode(
                    index = i + 7,
                    ring = 2,
                    angleDegrees = -60f + i * 60f,
                    normalizedRadius = 0.82f
                )
            )
        }
    }

    val edges: List<Pair<Int, Int>> = buildList {
        for (inner in 1..6) {
            add(0 to inner)
        }
        for (inner in 1..6) {
            val next = if (inner == 6) 1 else inner + 1
            add(inner to next)
        }
        for (i in 0 until 6) {
            val outer = i + 7
            val leftInner = i + 1
            val rightInner = if (i == 5) 1 else i + 2
            add(leftInner to outer)
            add(rightInner to outer)
        }
    }

    fun parentSlotsOf(slotIndex: Int): List<Int> {
        if (slotIndex !in 7..12) return listOf(0)
        val i = slotIndex - 7
        val leftInner = i + 1
        val rightInner = if (i == 5) 1 else i + 2
        return listOf(leftInner, rightInner)
    }
}
