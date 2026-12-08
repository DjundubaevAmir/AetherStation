package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.data.security.PasswordHasher
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Slice2Tests {

    private val engine = SimulationEngine()

    @Test
    fun passwordHasher_hashesWithUniqueSaltAndVerifies() {
        val hash1 = PasswordHasher.hash("orbit2026")
        val hash2 = PasswordHasher.hash("orbit2026")

        assertNotEquals(hash1, hash2)
        assertTrue(PasswordHasher.verify("orbit2026", hash1))
        assertTrue(PasswordHasher.verify("orbit2026", hash2))
        assertFalse(PasswordHasher.verify("wrongpass", hash1))
        assertFalse(PasswordHasher.verify("orbit2026", "malformed"))
    }

    @Test
    fun europaScenario_startsWithFusionReactorAndRecordsTelemetry() {
        var state = engine.createInitialState(ScenarioCatalog.EUROPA_CRYOSPHERE, "Европа-Альфа")

        assertEquals("Европа-Альфа", state.stationName)
        assertEquals(ModuleType.FUSION_REACTOR, state.moduleAt(1)?.type)
        assertEquals(1, state.telemetry.size)

        state = engine.advanceSol(state)
        state = engine.advanceSol(state)

        assertEquals(3, state.currentSol)
        assertEquals(3, state.telemetry.size)
        assertEquals(3, state.telemetry.last().sol)
    }

    @Test
    fun scoreCalculator_rewardsVictoryAndHarderDifficulty() {
        val earthBase = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON)
            .copy(currentSol = 20, crewCount = 18, hullIntegrity = 90f, status = GameStatus.VICTORY)
        val marsBase = engine.createInitialState(ScenarioCatalog.MARS_ARES)
            .copy(currentSol = 20, crewCount = 18, hullIntegrity = 90f, status = GameStatus.VICTORY)
        val defeatEarth = earthBase.copy(status = GameStatus.DEFEAT_HULL)

        val earthScore = ScoreCalculator.calculate(earthBase)
        val marsScore = ScoreCalculator.calculate(marsBase)
        val defeatScore = ScoreCalculator.calculate(defeatEarth)

        assertTrue(earthScore > defeatScore)
        assertTrue(marsScore > earthScore)
    }
}
