package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.TechBranch
import com.bovorstudio.aetherstation.domain.model.TechModifiers
import com.bovorstudio.aetherstation.domain.model.Technology

object TechCatalog {
    const val TECH_PHOTOVOLTAICS = "tech_photovoltaics"
    const val TECH_SUPERCONDUCTORS = "tech_superconductors"
    const val TECH_TITANIUM_COMPOSITE = "tech_titanium_composite"
    const val TECH_QUANTUM_SHIELD = "tech_quantum_shield"

    const val TECH_MEMBRANE_FILTER = "tech_membrane_filter"
    const val TECH_AEROPONICS = "tech_aeroponics"
    const val TECH_PSYCH_ADAPTATION = "tech_psych_adaptation"
    const val TECH_EDEN_BIOSPHERE = "tech_eden_biosphere"

    const val TECH_AUTO_HARVESTERS = "tech_auto_harvesters"
    const val TECH_MODULAR_ASSEMBLY = "tech_modular_assembly"
    const val TECH_LAB_AI = "tech_lab_ai"
    const val TECH_HYPER_BEACON = "tech_hyper_beacon"

    val all: List<Technology> = listOf(
        // Branch A: Energy & Defense
        Technology(
            id = TECH_PHOTOVOLTAICS,
            title = "Фотоэлементы 2-го поколения",
            description = "Многослойные кремниевые панели повышают КПД солнечных массивов на любой орбите.",
            effectSummary = "+25% энергии от Солнечных массивов",
            branch = TechBranch.ENERGY_DEFENSE,
            tier = 1,
            scienceCost = 25
        ),
        Technology(
            id = TECH_SUPERCONDUCTORS,
            title = "Сверхпроводящие шины",
            description = "Минимизация потерь тока в магистралях систем жизнеобеспечения.",
            effectSummary = "-15% расхода ⚡ у отсеков Биосферы",
            branch = TechBranch.ENERGY_DEFENSE,
            tier = 2,
            scienceCost = 45,
            prerequisiteId = TECH_PHOTOVOLTAICS
        ),
        Technology(
            id = TECH_TITANIUM_COMPOSITE,
            title = "Титановый композит",
            description = "Армированные плиты корпуса снижают износ отсеков и удешевляют ремонт.",
            effectSummary = "-30% цены ремонта · -25% урона модулям",
            branch = TechBranch.ENERGY_DEFENSE,
            tier = 3,
            scienceCost = 70,
            prerequisiteId = TECH_SUPERCONDUCTORS
        ),
        Technology(
            id = TECH_QUANTUM_SHIELD,
            title = "Квантовый энергощит",
            description = "Резонансное поле усиливает регенерацию корпуса и отражает микрометеориты.",
            effectSummary = "+35% щитов · 50% доп. поглощения потоков",
            branch = TechBranch.ENERGY_DEFENSE,
            tier = 4,
            scienceCost = 105,
            prerequisiteId = TECH_TITANIUM_COMPOSITE
        ),

        // Branch B: Biosphere & Crew
        Technology(
            id = TECH_MEMBRANE_FILTER,
            title = "Мембранная фильтрация",
            description = "Графеновые фильтры ускоряют замкнутую регенерацию питьевой воды.",
            effectSummary = "+25% выработки Водоочистителей",
            branch = TechBranch.BIOSPHERE_CREW,
            tier = 1,
            scienceCost = 25
        ),
        Technology(
            id = TECH_AEROPONICS,
            title = "Аэропоника нового поколения",
            description = "Туманное орошение повышает урожайность ферм и экономит воду.",
            effectSummary = "+30% провизии · -25% расхода 💧 фермами",
            branch = TechBranch.BIOSPHERE_CREW,
            tier = 2,
            scienceCost = 45,
            prerequisiteId = TECH_MEMBRANE_FILTER
        ),
        Technology(
            id = TECH_PSYCH_ADAPTATION,
            title = "Психологическая адаптация",
            description = "Программы VR-релаксации и ротации смен стабилизируют мораль экипажа.",
            effectSummary = "+3% морали/сол · -40% штрафов морали",
            branch = TechBranch.BIOSPHERE_CREW,
            tier = 3,
            scienceCost = 70,
            prerequisiteId = TECH_AEROPONICS
        ),
        Technology(
            id = TECH_EDEN_BIOSPHERE,
            title = "Экосистема «Эдем»",
            description = "Саморегулируемая биосфера радикально снижает базовое потребление экипажа.",
            effectSummary = "-25% расхода O₂ и H₂O экипажем",
            branch = TechBranch.BIOSPHERE_CREW,
            tier = 4,
            scienceCost = 105,
            prerequisiteId = TECH_PSYCH_ADAPTATION
        ),

        // Branch C: Orbital Engineering
        Technology(
            id = TECH_AUTO_HARVESTERS,
            title = "Автономные сборщики",
            description = "Роевой алгоритм дронов ускоряет сбор орбитального сплава и руды.",
            effectSummary = "+30% добычи сплава в Дрон-доках",
            branch = TechBranch.ORBITAL_ENGINEERING,
            tier = 1,
            scienceCost = 25
        ),
        Technology(
            id = TECH_MODULAR_ASSEMBLY,
            title = "Модульная сборка",
            description = "Унифицированные стыковочные узлы удешевляют постройку и апгрейды.",
            effectSummary = "-20% стоимости постройки и апгрейдов",
            branch = TechBranch.ORBITAL_ENGINEERING,
            tier = 2,
            scienceCost = 50,
            prerequisiteId = TECH_AUTO_HARVESTERS
        ),
        Technology(
            id = TECH_LAB_AI,
            title = "ИИ-ассистент лабораторий",
            description = "Нейросетевой анализ экспериментов ускоряет накопление очков науки.",
            effectSummary = "+35% генерации очков науки 🔬",
            branch = TechBranch.ORBITAL_ENGINEERING,
            tier = 3,
            scienceCost = 75,
            prerequisiteId = TECH_MODULAR_ASSEMBLY
        ),
        Technology(
            id = TECH_HYPER_BEACON,
            title = "Гиперпространственный маяк",
            description = "Венец инженерии Bovor Studio: связывает станцию со всей Солнечной системой.",
            effectSummary = "+800 бонус к рейтингу · ачивка легенды",
            branch = TechBranch.ORBITAL_ENGINEERING,
            tier = 4,
            scienceCost = 115,
            prerequisiteId = TECH_LAB_AI
        )
    )

    fun byId(id: String): Technology? = all.find { it.id == id }

    fun byBranch(branch: TechBranch): List<Technology> =
        all.filter { it.branch == branch }.sortedBy { it.tier }

    fun computeModifiers(researchedIds: Set<String>): TechModifiers = TechModifiers(
        solarBonusMultiplier = if (TECH_PHOTOVOLTAICS in researchedIds) 1.25f else 1.0f,
        lifeSupportPowerMultiplier = if (TECH_SUPERCONDUCTORS in researchedIds) 0.85f else 1.0f,
        repairCostMultiplier = if (TECH_TITANIUM_COMPOSITE in researchedIds) 0.70f else 1.0f,
        moduleDamageMultiplier = if (TECH_TITANIUM_COMPOSITE in researchedIds) 0.75f else 1.0f,
        shieldBonusMultiplier = if (TECH_QUANTUM_SHIELD in researchedIds) 1.35f else 1.0f,
        blocksLightHazards = TECH_QUANTUM_SHIELD in researchedIds,
        waterOutputMultiplier = if (TECH_MEMBRANE_FILTER in researchedIds) 1.25f else 1.0f,
        foodOutputMultiplier = if (TECH_AEROPONICS in researchedIds) 1.30f else 1.0f,
        farmWaterUseMultiplier = if (TECH_AEROPONICS in researchedIds) 0.75f else 1.0f,
        passiveMoraleBonus = if (TECH_PSYCH_ADAPTATION in researchedIds) 3.0f else 0f,
        moralePenaltyMultiplier = if (TECH_PSYCH_ADAPTATION in researchedIds) 0.60f else 1.0f,
        crewLifeSupportUseMultiplier = if (TECH_EDEN_BIOSPHERE in researchedIds) 0.75f else 1.0f,
        alloyOutputMultiplier = if (TECH_AUTO_HARVESTERS in researchedIds) 1.30f else 1.0f,
        buildCostMultiplier = if (TECH_MODULAR_ASSEMBLY in researchedIds) 0.80f else 1.0f,
        scienceOutputMultiplier = if (TECH_LAB_AI in researchedIds) 1.35f else 1.0f,
        hasHyperBeacon = TECH_HYPER_BEACON in researchedIds
    )
}
