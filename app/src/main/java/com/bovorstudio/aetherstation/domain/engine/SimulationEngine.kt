package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.LogEntry
import com.bovorstudio.aetherstation.domain.model.LogSeverity
import com.bovorstudio.aetherstation.domain.model.ModuleCategory
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ResourceDelta
import com.bovorstudio.aetherstation.domain.model.Scenario
import com.bovorstudio.aetherstation.domain.model.StationModule
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.StationTopology
import com.bovorstudio.aetherstation.domain.model.TelemetryPoint
import kotlin.math.roundToInt

sealed interface ActionResult {
    data class Success(val state: StationState) : ActionResult
    data class Failure(val reason: String) : ActionResult
}

/**
 * Full deterministic simulation engine for AetherStation:
 * 4 orbital scenarios, 10 modules (Lvl 1..3), 12 technologies, 20 narrative crisis events,
 * telemetry history recording, and victory/defeat evaluation.
 */
class SimulationEngine {

    fun createInitialState(
        scenario: Scenario,
        stationName: String = scenario.title
    ): StationState {
        val powerStarter = if (scenario.solarEfficiency < 0.45f) {
            StationModule(slotIndex = 1, type = ModuleType.FUSION_REACTOR, level = 1)
        } else {
            StationModule(slotIndex = 1, type = ModuleType.SOLAR_ARRAY, level = 1)
        }

        val starterModules = listOf(
            StationModule(slotIndex = 0, type = ModuleType.COMMAND_CORE, level = 1),
            powerStarter,
            StationModule(slotIndex = 2, type = ModuleType.OXYGEN_GENERATOR, level = 1),
            StationModule(slotIndex = 3, type = ModuleType.WATER_RECYCLER, level = 1),
            StationModule(slotIndex = 4, type = ModuleType.HYDROPONICS_FARM, level = 1)
        )

        val capacity = starterModules.sumOf { it.crewCapacity }
        val initialCrew = scenario.startingCrew.coerceAtMost(capacity)

        val initialPoint = TelemetryPoint(
            sol = 1,
            oxygen = scenario.startingOxygen,
            water = scenario.startingWater,
            food = scenario.startingFood,
            morale = scenario.startingMorale,
            alloy = scenario.startingAlloy,
            science = scenario.startingScience,
            hull = 100f,
            crew = initialCrew
        )

        val resolvedName = stationName.ifBlank { scenario.title }
        val baseState = StationState(
            scenario = scenario,
            stationName = resolvedName,
            currentSol = 1,
            crewCount = initialCrew,
            crewCapacity = capacity,
            energyStorage = scenario.startingEnergyStorage,
            oxygen = scenario.startingOxygen,
            water = scenario.startingWater,
            food = scenario.startingFood,
            morale = scenario.startingMorale,
            alloy = scenario.startingAlloy,
            science = scenario.startingScience,
            hullIntegrity = 100f,
            modules = starterModules,
            telemetry = listOf(initialPoint),
            logs = listOf(
                LogEntry(
                    sol = 1,
                    severity = LogSeverity.INFO,
                    message = "Станция «$resolvedName» вышла на расчётную орбиту (${scenario.orbitLabel})."
                ),
                LogEntry(
                    sol = 1,
                    severity = LogSeverity.SUCCESS,
                    message = "Цель миссии: ${scenario.targetSols} солов, экипаж ≥ ${scenario.targetCrew}, технологии ≥ ${scenario.targetTechs}."
                )
            )
        )
        return baseState.copy(deltas = calculateDeltas(baseState))
    }

    fun effectiveBuildCost(state: StationState, type: ModuleType): Int {
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)
        return (type.buildCostAlloy * mods.buildCostMultiplier).roundToInt().coerceAtLeast(10)
    }

    fun effectiveUpgradeCost(state: StationState, module: StationModule): Int {
        if (!module.canUpgrade) return 0
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)
        return (module.upgradeCostAlloy * mods.buildCostMultiplier).roundToInt().coerceAtLeast(10)
    }

    fun effectiveRepairCost(state: StationState, module: StationModule): Int {
        if (!module.needsRepair) return 0
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)
        return (module.repairCostAlloy * mods.repairCostMultiplier).roundToInt().coerceAtLeast(4)
    }

    fun calculateDeltas(state: StationState): ResourceDelta {
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)

        var energyGen = 0f
        var energyConsumed = 0f
        var oxygenProd = 0f
        var waterProd = 0f
        var foodProd = 0f
        var moraleProd = mods.passiveMoraleBonus
        var alloyProd = 0f
        var scienceProd = 0f
        var hullRegen = 0f

        val moraleEfficiency = when {
            state.morale >= 80f -> 1.15f
            state.morale < 30f -> 0.75f
            else -> 1.0f
        }

        for (module in state.modules) {
            val factor = module.effectiveFactor
            if (factor <= 0f) continue

            val type = module.type
            val outMul = type.outputMultiplier(module.level) * factor
            val powMul = type.powerConsumptionMultiplier(module.level)

            // Energy
            if (type.energyDelta >= 0f) {
                val solarScale = if (type.isSolarDependent) {
                    state.scenario.solarEfficiency * mods.solarBonusMultiplier
                } else {
                    1f
                }
                energyGen += type.energyDelta * outMul * solarScale
            } else {
                val lifeSupportDiscount = if (type.category == ModuleCategory.LIFE_SUPPORT) {
                    mods.lifeSupportPowerMultiplier
                } else {
                    1f
                }
                energyConsumed += (-type.energyDelta) * powMul * lifeSupportDiscount
            }

            // Oxygen
            oxygenProd += if (type.oxygenDelta >= 0f) type.oxygenDelta * outMul else type.oxygenDelta * factor

            // Water (Recyclers benefit from Membrane Filter + Orbit; Hydroponics water use reduced by Aeroponics)
            waterProd += if (type.waterDelta >= 0f) {
                type.waterDelta * outMul * state.scenario.waterOutputMultiplier * mods.waterOutputMultiplier
            } else {
                val farmScale = if (type == ModuleType.HYDROPONICS_FARM) mods.farmWaterUseMultiplier else 1f
                type.waterDelta * factor * farmScale
            }

            // Food (Aeroponics bonus)
            foodProd += if (type.foodDelta >= 0f) {
                type.foodDelta * outMul * mods.foodOutputMultiplier
            } else {
                type.foodDelta * factor
            }

            // Morale, Alloy, Science, Shields
            moraleProd += type.moraleDelta * factor
            alloyProd += type.alloyDelta * outMul * moraleEfficiency *
                state.scenario.alloyOutputMultiplier * mods.alloyOutputMultiplier
            scienceProd += type.scienceDelta * outMul * moraleEfficiency * mods.scienceOutputMultiplier
            hullRegen += type.hullRegenDelta * outMul * mods.shieldBonusMultiplier
        }

        val crewOxygenUse = state.crewCount * OXYGEN_PER_CREW * mods.crewLifeSupportUseMultiplier
        val crewWaterUse = state.crewCount * WATER_PER_CREW * mods.crewLifeSupportUseMultiplier
        val crewFoodUse = state.crewCount * FOOD_PER_CREW

        val energyNet = energyGen - energyConsumed
        val waterDelta = waterProd - crewWaterUse
        val effectiveFoodProd = if (state.water <= 0.1f && waterDelta < 0f) 0f else foodProd

        var moralePenalty = 0f
        if (state.crewCount > state.crewCapacity) moralePenalty += 5f
        if (energyNet < 0f && state.energyStorage <= 0.1f) moralePenalty += 6f
        if (state.water <= 0.1f) moralePenalty += 8f
        if (state.food <= 0.1f) moralePenalty += 10f
        if (state.oxygen <= 0.1f) moralePenalty += 12f

        var netMorale = moraleProd - (moralePenalty * mods.moralePenaltyMultiplier)
        if (netMorale == 0f && state.morale > 60f) {
            netMorale = -0.5f
        }

        return ResourceDelta(
            energyNet = energyNet,
            energyGenerated = energyGen,
            energyConsumed = energyConsumed,
            oxygenDelta = oxygenProd - crewOxygenUse,
            waterDelta = waterDelta,
            foodDelta = effectiveFoodProd - crewFoodUse,
            moraleDelta = netMorale,
            alloyDelta = alloyProd,
            scienceDelta = scienceProd,
            hullDelta = hullRegen
        )
    }

    fun buildModule(
        state: StationState,
        slotIndex: Int,
        type: ModuleType
    ): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        if (slotIndex !in 1 until StationTopology.TOTAL_SLOTS) {
            return ActionResult.Failure("Недопустимый слот стыковки.")
        }
        if (!type.isBuildable) {
            return ActionResult.Failure("Этот отсек нельзя построить повторно.")
        }
        if (!state.isSlotUnlocked(slotIndex)) {
            return ActionResult.Failure("Сначала постройте смежный отсек во внутреннем кольце.")
        }
        if (state.moduleAt(slotIndex) != null) {
            return ActionResult.Failure("Слот уже занят другим модулем.")
        }
        val cost = effectiveBuildCost(state, type)
        if (state.alloy < cost) {
            return ActionResult.Failure("Недостаточно сплава (нужно $cost 🔩).")
        }

        val newModule = StationModule(slotIndex = slotIndex, type = type, level = 1)
        val updatedModules = state.modules + newModule
        val updatedState = state.copy(
            alloy = state.alloy - cost,
            modules = updatedModules,
            crewCapacity = updatedModules.sumOf { it.crewCapacity },
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.SUCCESS,
                    message = "Построен отсек «${type.title}» в слоте #$slotIndex (-$cost 🔩)."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun upgradeModule(state: StationState, slotIndex: Int): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        val module = state.moduleAt(slotIndex)
            ?: return ActionResult.Failure("В слоте #$slotIndex нет модуля.")
        if (!module.canUpgrade) {
            return ActionResult.Failure("Достигнут максимальный уровень модуля.")
        }
        val cost = effectiveUpgradeCost(state, module)
        if (state.alloy < cost) {
            return ActionResult.Failure("Недостаточно сплава для апгрейда (нужно $cost 🔩).")
        }

        val upgraded = module.copy(level = module.level + 1, healthPercent = 100f)
        val updatedModules = state.modules.map { if (it.slotIndex == slotIndex) upgraded else it }
        val updatedState = state.copy(
            alloy = state.alloy - cost,
            modules = updatedModules,
            crewCapacity = updatedModules.sumOf { it.crewCapacity },
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.SUCCESS,
                    message = "«${module.type.title}» модернизирован до ур. ${upgraded.level} (-$cost 🔩)."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun toggleModulePower(state: StationState, slotIndex: Int): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        val module = state.moduleAt(slotIndex)
            ?: return ActionResult.Failure("Модуль не найден.")
        if (module.isCore) {
            return ActionResult.Failure("Командное ядро нельзя обесточить.")
        }

        val toggled = module.copy(isPowered = !module.isPowered)
        val updatedModules = state.modules.map { if (it.slotIndex == slotIndex) toggled else it }
        val statusLabel = if (toggled.isPowered) "подключён к сети" else "переведён в спящий режим"
        val updatedState = state.copy(
            modules = updatedModules,
            crewCapacity = updatedModules.sumOf { it.crewCapacity },
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.INFO,
                    message = "«${module.type.title}» (слот #$slotIndex) $statusLabel."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun repairModule(state: StationState, slotIndex: Int): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        val module = state.moduleAt(slotIndex)
            ?: return ActionResult.Failure("Модуль не найден.")
        if (!module.needsRepair) {
            return ActionResult.Failure("Модуль полностью исправен.")
        }
        val cost = effectiveRepairCost(state, module)
        if (state.alloy < cost) {
            return ActionResult.Failure("Недостаточно сплава для ремонта (нужно $cost 🔩).")
        }

        val repaired = module.copy(healthPercent = 100f)
        val updatedModules = state.modules.map { if (it.slotIndex == slotIndex) repaired else it }
        val updatedState = state.copy(
            alloy = state.alloy - cost,
            modules = updatedModules,
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.SUCCESS,
                    message = "Отремонтирован «${module.type.title}» (-$cost 🔩)."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun demolishModule(state: StationState, slotIndex: Int): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        val module = state.moduleAt(slotIndex)
            ?: return ActionResult.Failure("Модуль не найден.")
        if (module.isCore) {
            return ActionResult.Failure("Невозможно демонтировать Командное ядро.")
        }

        val refund = module.type.refundOnDemolish(module.level)
        val updatedModules = state.modules.filterNot { it.slotIndex == slotIndex }
        val updatedState = state.copy(
            alloy = state.alloy + refund,
            modules = updatedModules,
            crewCapacity = updatedModules.sumOf { it.crewCapacity },
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.WARNING,
                    message = "Демонтирован «${module.type.title}» (+$refund 🔩 возвращено)."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun researchTechnology(state: StationState, techId: String): ActionResult {
        if (state.status != GameStatus.ACTIVE) {
            return ActionResult.Failure("Экспедиция уже завершена.")
        }
        val tech = TechCatalog.byId(techId)
            ?: return ActionResult.Failure("Технология не найдена.")
        if (techId in state.researchedTechIds) {
            return ActionResult.Failure("Технология «${tech.title}» уже изучена.")
        }
        if (tech.prerequisiteId != null && tech.prerequisiteId !in state.researchedTechIds) {
            val req = TechCatalog.byId(tech.prerequisiteId)?.title ?: tech.prerequisiteId
            return ActionResult.Failure("Сначала исследуйте «$req».")
        }
        if (state.science < tech.scienceCost) {
            return ActionResult.Failure("Недостаточно очков науки (нужно ${tech.scienceCost} 🔬).")
        }

        val updatedTechs = state.researchedTechIds + techId
        val updatedState = state.copy(
            science = state.science - tech.scienceCost,
            researchedTechIds = updatedTechs,
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = LogSeverity.SUCCESS,
                    message = "Исследовано: «${tech.title}» (${tech.effectSummary})."
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun resolveCrisis(state: StationState, choiceId: String): ActionResult {
        val crisis = state.activeCrisis
            ?: return ActionResult.Failure("Нет активного кризисного события.")
        val choice = crisis.choices.find { it.id == choiceId }
            ?: return ActionResult.Failure("Недопустимый вариант решения.")

        if (state.alloy < choice.requiredAlloy) {
            return ActionResult.Failure("Недостаточно сплава (нужно ${choice.requiredAlloy.toInt()} 🔩).")
        }
        if (state.science < choice.requiredScience) {
            return ActionResult.Failure("Недостаточно науки (нужно ${choice.requiredScience.toInt()} 🔬).")
        }
        if (state.water < choice.requiredWater) {
            return ActionResult.Failure("Недостаточно воды (нужно ${choice.requiredWater.toInt()} 💧).")
        }
        if (state.food < choice.requiredFood) {
            return ActionResult.Failure("Недостаточно провизии (нужно ${choice.requiredFood.toInt()} 🌱).")
        }
        if (state.energyStorage < choice.requiredEnergy) {
            return ActionResult.Failure("Недостаточно заряда батарей (нужно ${choice.requiredEnergy.toInt()} ⚡).")
        }

        val eff = choice.effect
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)
        val adjustedMoraleDelta = if (eff.moraleDelta < 0f) {
            eff.moraleDelta * mods.moralePenaltyMultiplier
        } else {
            eff.moraleDelta
        }

        var updatedModules = state.modules
        if (eff.moduleDamage > 0f) {
            val buildables = updatedModules.filter { !it.isCore }
            val target = buildables.getOrNull(state.currentSol % buildables.size.coerceAtLeast(1))
            if (target != null) {
                val dmg = eff.moduleDamage * mods.moduleDamageMultiplier
                updatedModules = updatedModules.map { m ->
                    if (m.slotIndex == target.slotIndex) {
                        m.copy(healthPercent = (m.healthPercent - dmg).coerceAtLeast(15f))
                    } else {
                        m
                    }
                }
            }
        }
        if (eff.repairAllModules > 0f) {
            updatedModules = updatedModules.map { m ->
                m.copy(healthPercent = (m.healthPercent + eff.repairAllModules).coerceAtMost(100f))
            }
        }

        val newHull = (state.hullIntegrity + eff.hullDelta).coerceIn(0f, 100f)
        val newStatus = if (newHull <= 0.1f) GameStatus.DEFEAT_HULL else state.status

        val updatedState = state.copy(
            energyStorage = (state.energyStorage + eff.energyDelta).coerceIn(0f, state.maxEnergyStorage),
            oxygen = (state.oxygen + eff.oxygenDelta).coerceIn(0f, MAX_RESOURCE_CAP),
            water = (state.water + eff.waterDelta).coerceIn(0f, MAX_RESOURCE_CAP),
            food = (state.food + eff.foodDelta).coerceIn(0f, MAX_RESOURCE_CAP),
            morale = (state.morale + adjustedMoraleDelta).coerceIn(0f, 100f),
            alloy = (state.alloy + eff.alloyDelta).coerceAtLeast(0f),
            science = (state.science + eff.scienceDelta).coerceAtLeast(0f),
            hullIntegrity = newHull,
            crewCount = (state.crewCount + eff.crewDelta).coerceIn(1, (state.crewCapacity + 4).coerceAtLeast(state.crewCount)),
            modules = updatedModules,
            activeCrisis = null,
            seenCrisisIds = state.seenCrisisIds + crisis.id,
            crisesResolved = state.crisesResolved + 1,
            status = newStatus,
            logs = prependLog(
                state.logs,
                LogEntry(
                    sol = state.currentSol,
                    severity = if (eff.hullDelta < 0f || eff.moraleDelta < 0f) LogSeverity.WARNING else LogSeverity.SUCCESS,
                    message = choice.outcomeLog
                )
            )
        )
        return ActionResult.Success(updatedState.copy(deltas = calculateDeltas(updatedState)))
    }

    fun advanceSol(state: StationState): StationState {
        if (state.status != GameStatus.ACTIVE) return state
        if (state.activeCrisis != null) return state

        val nextSol = state.currentSol + 1
        var logs = state.logs
        val deltas = calculateDeltas(state)
        val mods = TechCatalog.computeModifiers(state.researchedTechIds)

        val newEnergyStorage = (state.energyStorage + deltas.energyNet)
            .coerceIn(0f, state.maxEnergyStorage)
        var modules = state.modules

        if (deltas.energyNet < 0f && newEnergyStorage <= 0f) {
            logs = prependLog(
                logs,
                LogEntry(
                    sol = nextSol,
                    severity = LogSeverity.CRITICAL,
                    message = "Дефицит энергии! Батареи разряжены — отключите лишние отсеки или постройте генерацию."
                )
            )
        }

        val newOxygen = (state.oxygen + deltas.oxygenDelta).coerceIn(0f, MAX_RESOURCE_CAP)
        val newWater = (state.water + deltas.waterDelta).coerceIn(0f, MAX_RESOURCE_CAP)
        val newFood = (state.food + deltas.foodDelta).coerceIn(0f, MAX_RESOURCE_CAP)
        val newAlloy = (state.alloy + deltas.alloyDelta).coerceAtLeast(0f)
        val newScience = (state.science + deltas.scienceDelta).coerceAtLeast(0f)
        val newMorale = (state.morale + deltas.moraleDelta).coerceIn(0f, 100f)

        var newHull = (state.hullIntegrity + deltas.hullDelta).coerceIn(0f, 100f)
        val hazardInterval = state.scenario.hazardIntervalSols.coerceAtLeast(3)
        if (nextSol % hazardInterval == 0) {
            val hasShield = modules.any { it.type == ModuleType.SHIELD_GENERATOR && it.isPowered }
            val baseHullDmg = when (state.scenario.difficultyStars) {
                1 -> 7f
                2 -> 9f
                3 -> 10f
                else -> 13f
            }
            val quantumScale = if (mods.blocksLightHazards && hasShield) 0.5f else 1.0f
            val hullDamage = (if (hasShield) baseHullDmg * 0.45f else baseHullDmg) * quantumScale
            newHull = (newHull - hullDamage).coerceIn(0f, 100f)

            val buildables = modules.filter { !it.isCore }
            val targetModule = buildables.getOrNull((nextSol / hazardInterval) % buildables.size.coerceAtLeast(1))
            if (targetModule != null) {
                val modDmg = (if (hasShield) 6f else 14f) * mods.moduleDamageMultiplier * quantumScale
                modules = modules.map { m ->
                    if (m.slotIndex == targetModule.slotIndex) {
                        m.copy(healthPercent = (m.healthPercent - modDmg).coerceAtLeast(15f))
                    } else {
                        m
                    }
                }
                logs = prependLog(
                    logs,
                    LogEntry(
                        sol = nextSol,
                        severity = if (hasShield) LogSeverity.INFO else LogSeverity.WARNING,
                        message = if (hasShield) {
                            "Щиты ослабили метеоритный поток (корпус -${hullDamage.toInt()}%, «${targetModule.type.title}» -${modDmg.toInt()}% прочн.)."
                        } else {
                            "Метеоритный поток! Корпус -${hullDamage.toInt()}%, повреждён «${targetModule.type.title}»."
                        }
                    )
                )
            }
        }

        val capacity = modules.sumOf { it.crewCapacity }
        var newCrew = state.crewCount
        if (nextSol % 4 == 0 && newCrew < capacity && newMorale >= 50f && newOxygen > 20f && newFood > 20f) {
            val arriving = (capacity - newCrew).coerceAtMost(2)
            newCrew += arriving
            logs = prependLog(
                logs,
                LogEntry(
                    sol = nextSol,
                    severity = LogSeverity.SUCCESS,
                    message = "Стыковка шаттла снабжения: прибыло +$arriving колониста (экипаж: $newCrew/$capacity)."
                )
            )
        }

        val zeroO2Streak = if (newOxygen <= 0.1f) state.zeroOxygenStreak + 1 else 0
        val zeroMoraleStreak = if (newMorale <= 0.1f) state.zeroMoraleStreak + 1 else 0

        if (zeroO2Streak > 0) {
            logs = prependLog(
                logs,
                LogEntry(
                    sol = nextSol,
                    severity = LogSeverity.CRITICAL,
                    message = "ТРЕВОГА: Запас кислорода исчерпан ($zeroO2Streak/3 сола до критического отказа)!"
                )
            )
        }

        val newStatus = when {
            newHull <= 0.1f -> GameStatus.DEFEAT_HULL
            zeroO2Streak >= 3 -> GameStatus.DEFEAT_OXYGEN
            zeroMoraleStreak >= 2 -> GameStatus.DEFEAT_MORALE
            nextSol >= state.scenario.targetSols &&
                newCrew >= state.scenario.targetCrew &&
                state.researchedTechIds.size >= state.scenario.targetTechs -> GameStatus.VICTORY
            else -> GameStatus.ACTIVE
        }

        if (newStatus == GameStatus.VICTORY) {
            logs = prependLog(
                logs,
                LogEntry(
                    sol = nextSol,
                    severity = LogSeverity.SUCCESS,
                    message = "МИССИЯ ВЫПОЛНЕНА! Станция «${state.stationName}» успешно закрепилась на орбите!"
                )
            )
        } else if (newStatus != GameStatus.ACTIVE) {
            logs = prependLog(
                logs,
                LogEntry(
                    sol = nextSol,
                    severity = LogSeverity.CRITICAL,
                    message = "ЭКСПЕДИЦИЯ ПРЕРВАНА: критический отказ систем станции."
                )
            )
        }

        // Trigger a narrative crisis every 3 sols starting at sol 3 when mission is active
        val triggeredCrisis = if (newStatus == GameStatus.ACTIVE && nextSol >= 3 && nextSol % 3 == 0) {
            CrisisCatalog.pickNextEvent(nextSol, state.seenCrisisIds)
        } else {
            null
        }

        val newPoint = TelemetryPoint(
            sol = nextSol,
            oxygen = newOxygen,
            water = newWater,
            food = newFood,
            morale = newMorale,
            alloy = newAlloy,
            science = newScience,
            hull = newHull,
            crew = newCrew
        )

        val nextState = state.copy(
            currentSol = nextSol,
            crewCount = newCrew,
            crewCapacity = capacity,
            energyStorage = newEnergyStorage,
            oxygen = newOxygen,
            water = newWater,
            food = newFood,
            morale = newMorale,
            alloy = newAlloy,
            science = newScience,
            hullIntegrity = newHull,
            zeroOxygenStreak = zeroO2Streak,
            zeroMoraleStreak = zeroMoraleStreak,
            modules = modules,
            activeCrisis = triggeredCrisis,
            telemetry = (state.telemetry + newPoint).takeLast(MAX_TELEMETRY_POINTS),
            logs = logs,
            status = newStatus
        )
        return nextState.copy(deltas = calculateDeltas(nextState))
    }

    private fun prependLog(logs: List<LogEntry>, entry: LogEntry): List<LogEntry> {
        return (listOf(entry) + logs).take(MAX_LOGS)
    }

    companion object {
        const val OXYGEN_PER_CREW = 2.0f
        const val WATER_PER_CREW = 1.5f
        const val FOOD_PER_CREW = 1.5f
        const val MAX_RESOURCE_CAP = 999f
        private const val MAX_LOGS = 25
        private const val MAX_TELEMETRY_POINTS = 30
    }
}
