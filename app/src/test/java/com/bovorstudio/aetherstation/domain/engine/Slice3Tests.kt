package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Slice3Tests {

    private val engine = SimulationEngine()

    @Test
    fun catalogs_matchGddCounts() {
        assertEquals(12, TechCatalog.all.size)
        assertEquals(20, CrisisCatalog.all.size)
        assertEquals(15, AchievementCatalog.all.size)
        assertEquals(4, ScenarioCatalog.all.size)
    }

    @Test
    fun techTree_enforcesPrerequisitesAndAppliesModifiers() {
        var state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON).copy(science = 200f)
        val initialEnergyGen = state.deltas.energyGenerated
        val initialBuildCost = engine.effectiveBuildCost(state, ModuleType.SCIENCE_LAB)

        // Tier 2 blocked before Tier 1
        assertTrue(engine.researchTechnology(state, TechCatalog.TECH_SUPERCONDUCTORS) is ActionResult.Failure)

        // Research Photovoltaics (+25% solar)
        state = (engine.researchTechnology(state, TechCatalog.TECH_PHOTOVOLTAICS) as ActionResult.Success).state
        assertTrue(state.deltas.energyGenerated > initialEnergyGen)

        // Research Auto Harvesters -> Modular Assembly (-20% build cost)
        state = (engine.researchTechnology(state, TechCatalog.TECH_AUTO_HARVESTERS) as ActionResult.Success).state
        state = (engine.researchTechnology(state, TechCatalog.TECH_MODULAR_ASSEMBLY) as ActionResult.Success).state
        assertTrue(engine.effectiveBuildCost(state, ModuleType.SCIENCE_LAB) < initialBuildCost)
    }

    @Test
    fun crisisLifecycle_triggersPausesAdvanceAndResolves() {
        var state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        // Sol 1 -> 2 -> 3 triggers a crisis
        state = engine.advanceSol(state)
        state = engine.advanceSol(state)
        assertEquals(3, state.currentSol)
        assertNotNull(state.activeCrisis)

        // Advancing while crisis is active is blocked
        val blocked = engine.advanceSol(state)
        assertEquals(3, blocked.currentSol)

        // Resolve crisis with last (always-safe/fallback) choice
        val crisis = state.activeCrisis!!
        val resolved = (engine.resolveCrisis(state, crisis.choices.last().id) as ActionResult.Success).state
        assertNull(resolved.activeCrisis)
        assertEquals(1, resolved.crisesResolved)
        assertTrue(crisis.id in resolved.seenCrisisIds)
    }

    @Test
    fun achievementsAndBeaconScore_evaluateAccurately() {
        val state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON).copy(
            currentSol = 20,
            crewCount = 24,
            crisesResolved = 4,
            researchedTechIds = setOf(
                TechCatalog.TECH_AUTO_HARVESTERS,
                TechCatalog.TECH_MODULAR_ASSEMBLY,
                TechCatalog.TECH_LAB_AI,
                TechCatalog.TECH_HYPER_BEACON
            ),
            status = GameStatus.VICTORY
        )
        val unlocked = AchievementCatalog.evaluateUnlockedIds(state)

        assertTrue("first_launch" in unlocked)
        assertTrue("crisis_manager" in unlocked)
        assertTrue("science_pioneer" in unlocked)
        assertTrue("hyper_beacon" in unlocked)
        assertTrue("orbit_metropolis" in unlocked)
        assertTrue("earth_victor" in unlocked)

        val scoreWithBeacon = ScoreCalculator.calculate(state)
        val scoreWithoutBeacon = ScoreCalculator.calculate(
            state.copy(researchedTechIds = state.researchedTechIds - TechCatalog.TECH_HYPER_BEACON)
        )
        assertTrue(scoreWithBeacon > scoreWithoutBeacon + 800)
    }
}
