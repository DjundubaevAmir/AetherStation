package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.StationState
import kotlin.math.roundToInt

object ScoreCalculator {
    fun calculate(state: StationState): Int {
        val isVictory = state.status == GameStatus.VICTORY
        val difficultyMultiplier = when (state.scenario.difficultyStars) {
            1 -> 1.0f
            2 -> 1.25f
            3 -> 1.55f
            else -> 1.9f
        }
        val beaconBonus = if (TechCatalog.TECH_HYPER_BEACON in state.researchedTechIds) 800 else 0
        val baseScore = (state.currentSol * 50) +
            (state.crewCount * 80) +
            (state.researchedTechIds.size * 150) +
            (state.crisesResolved * 60) +
            (state.hullIntegrity.roundToInt() * 10) +
            beaconBonus +
            if (isVictory) 1200 else 0

        return (baseScore * difficultyMultiplier).roundToInt()
    }
}
