package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationEngineTest {

    private val engine = SimulationEngine()

    @Test
    fun initialState_hasStarterModulesAndActiveStatus() {
        val state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)

        assertEquals(1, state.currentSol)
        assertEquals(GameStatus.ACTIVE, state.status)
        assertEquals(5, state.modules.size)
        assertEquals(6, state.crewCount)
        assertEquals(6, state.crewCapacity)
        assertTrue(state.deltas.oxygenDelta > 0f)
        assertTrue(state.deltas.foodDelta > 0f)
        assertTrue(state.logs.isNotEmpty())
    }

    @Test
    fun buildModule_deductsAlloyUpdatesCapacityAndUnlocksOuterRing() {
        val initial = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        // Outer slot 11 depends on inner slots 5 and 6 (both initially empty)
        assertFalse(initial.isSlotUnlocked(11))

        val result = engine.buildModule(initial, slotIndex = 5, type = ModuleType.HABITAT_MODULE)
        assertTrue(result is ActionResult.Success)

        val updated = (result as ActionResult.Success).state
        assertEquals(initial.alloy - ModuleType.HABITAT_MODULE.buildCostAlloy, updated.alloy, 0.01f)
        assertEquals(12, updated.crewCapacity)
        assertNotNull(updated.moduleAt(5))
        assertTrue(updated.isSlotUnlocked(11))
    }

    @Test
    fun buildModule_onLockedOuterSlot_returnsFailure() {
        val initial = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        val result = engine.buildModule(initial, slotIndex = 11, type = ModuleType.SOLAR_ARRAY)

        assertTrue(result is ActionResult.Failure)
    }

    @Test
    fun upgradeToggleAndDemolish_behaveCorrectly() {
        val initial = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        val built = (engine.buildModule(initial, 5, ModuleType.DRONE_DOCK) as ActionResult.Success).state

        val upgraded = (engine.upgradeModule(built, 5) as ActionResult.Success).state
        assertEquals(2, upgraded.moduleAt(5)?.level)

        val poweredOff = (engine.toggleModulePower(upgraded, 5) as ActionResult.Success).state
        assertEquals(false, poweredOff.moduleAt(5)?.isPowered)
        assertTrue(poweredOff.deltas.alloyDelta < upgraded.deltas.alloyDelta)

        val demolished = (engine.demolishModule(poweredOff, 5) as ActionResult.Success).state
        assertNull(demolished.moduleAt(5))
        assertTrue(demolished.alloy > poweredOff.alloy)

        // Core cannot be demolished or powered off
        assertTrue(engine.demolishModule(demolished, 0) is ActionResult.Failure)
        assertTrue(engine.toggleModulePower(demolished, 0) is ActionResult.Failure)
    }

    @Test
    fun advanceSol_arrivesCrewAndReachesVictoryAtTargetSol() {
        var state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        // Add habitats, power & science to support >= 18 crew and >= 2 technologies
        state = state.copy(alloy = 600f, science = 100f)
        state = (engine.buildModule(state, 5, ModuleType.HABITAT_MODULE) as ActionResult.Success).state
        state = (engine.buildModule(state, 6, ModuleType.HABITAT_MODULE) as ActionResult.Success).state
        state = (engine.buildModule(state, 7, ModuleType.FUSION_REACTOR) as ActionResult.Success).state
        state = (engine.buildModule(state, 8, ModuleType.OXYGEN_GENERATOR) as ActionResult.Success).state
        state = (engine.buildModule(state, 9, ModuleType.WATER_RECYCLER) as ActionResult.Success).state
        state = (engine.buildModule(state, 10, ModuleType.HYDROPONICS_FARM) as ActionResult.Success).state
        state = (engine.buildModule(state, 11, ModuleType.MEDBAY_LOUNGE) as ActionResult.Success).state
        state = (engine.buildModule(state, 12, ModuleType.SHIELD_GENERATOR) as ActionResult.Success).state

        state = (engine.researchTechnology(state, TechCatalog.TECH_PHOTOVOLTAICS) as ActionResult.Success).state
        state = (engine.researchTechnology(state, TechCatalog.TECH_MEMBRANE_FILTER) as ActionResult.Success).state

        // Simulate enough sols for shuttles + target sols, resolving crises automatically
        repeat(30) {
            if (state.status == GameStatus.ACTIVE) {
                state = engine.advanceSol(state)
                val crisis = state.activeCrisis
                if (crisis != null) {
                    val safeChoice = crisis.choices.last()
                    state = (engine.resolveCrisis(state, safeChoice.id) as ActionResult.Success).state
                }
            }
        }

        assertEquals(GameStatus.VICTORY, state.status)
        assertTrue(state.crewCount >= ScenarioCatalog.EARTH_HORIZON.targetCrew)
        assertTrue(state.researchedTechIds.size >= ScenarioCatalog.EARTH_HORIZON.targetTechs)
    }

    @Test
    fun zeroOxygenThreeSols_triggersDefeatOxygen() {
        var state = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
        // Power off oxygen & hydroponics and drain O2
        state = (engine.toggleModulePower(state, 2) as ActionResult.Success).state
        state = (engine.toggleModulePower(state, 4) as ActionResult.Success).state
        state = state.copy(oxygen = 0f)

        state = engine.advanceSol(state)
        assertEquals(GameStatus.ACTIVE, state.status)
        state = engine.advanceSol(state)
        state.activeCrisis?.let { crisis ->
            state = (engine.resolveCrisis(state, crisis.choices.last().id) as ActionResult.Success).state
        }
        assertEquals(GameStatus.ACTIVE, state.status)
        state = engine.advanceSol(state)
        assertEquals(GameStatus.DEFEAT_OXYGEN, state.status)
    }
}
