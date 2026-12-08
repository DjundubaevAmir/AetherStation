package com.bovorstudio.aetherstation.domain.model

enum class ModuleCategory(val title: String) {
    CORE("Ядро"),
    POWER("Энергетика"),
    LIFE_SUPPORT("Биосфера"),
    CREW("Экипаж"),
    INDUSTRY("Добыча и наука"),
    DEFENSE("Защита")
}

enum class ModuleType(
    val title: String,
    val shortCode: String,
    val description: String,
    val category: ModuleCategory,
    val buildCostAlloy: Int,
    val energyDelta: Float,
    val oxygenDelta: Float = 0f,
    val waterDelta: Float = 0f,
    val foodDelta: Float = 0f,
    val moraleDelta: Float = 0f,
    val alloyDelta: Float = 0f,
    val scienceDelta: Float = 0f,
    val hullRegenDelta: Float = 0f,
    val crewCapacityBonus: Int = 0,
    val isSolarDependent: Boolean = false,
    val isBuildable: Boolean = true
) {
    COMMAND_CORE(
        title = "Командное ядро",
        shortCode = "CORE",
        description = "Центральный узел управления станцией, базовые батареи и шлюз.",
        category = ModuleCategory.CORE,
        buildCostAlloy = 0,
        energyDelta = 14f,
        oxygenDelta = 6f,
        waterDelta = 6f,
        foodDelta = 6f,
        alloyDelta = 4f,
        scienceDelta = 2f,
        crewCapacityBonus = 6,
        isBuildable = false
    ),
    SOLAR_ARRAY(
        title = "Солнечный массив",
        shortCode = "SOL",
        description = "Вырабатывает чистую энергию. Эффективность зависит от орбиты.",
        category = ModuleCategory.POWER,
        buildCostAlloy = 30,
        energyDelta = 14f,
        isSolarDependent = true
    ),
    FUSION_REACTOR(
        title = "Термоядерный реактор",
        shortCode = "FUS",
        description = "Мощный стабильный источник энергии, расходует воду на охлаждение.",
        category = ModuleCategory.POWER,
        buildCostAlloy = 75,
        energyDelta = 35f,
        waterDelta = -3f
    ),
    OXYGEN_GENERATOR(
        title = "Генератор O₂",
        shortCode = "O2",
        description = "Электролиз воды для стабильного снабжения станции кислородом.",
        category = ModuleCategory.LIFE_SUPPORT,
        buildCostAlloy = 35,
        energyDelta = -6f,
        oxygenDelta = 18f,
        waterDelta = -2f
    ),
    WATER_RECYCLER(
        title = "Водоочиститель",
        shortCode = "H2O",
        description = "Замкнутый цикл регенерации и очистки питьевой воды.",
        category = ModuleCategory.LIFE_SUPPORT,
        buildCostAlloy = 35,
        energyDelta = -5f,
        waterDelta = 16f
    ),
    HYDROPONICS_FARM(
        title = "Гидропонная ферма",
        shortCode = "BIO",
        description = "Выращивает свежую провизию и дополнительно обогащает воздух O₂.",
        category = ModuleCategory.LIFE_SUPPORT,
        buildCostAlloy = 40,
        energyDelta = -7f,
        oxygenDelta = 4f,
        waterDelta = -4f,
        foodDelta = 16f
    ),
    HABITAT_MODULE(
        title = "Жилой отсек",
        shortCode = "HAB",
        description = "Комфортные каюты для новых членов экипажа и прирост морали.",
        category = ModuleCategory.CREW,
        buildCostAlloy = 45,
        energyDelta = -6f,
        moraleDelta = 2f,
        crewCapacityBonus = 6
    ),
    MEDBAY_LOUNGE(
        title = "Медотсек и отдых",
        shortCode = "MED",
        description = "Поддерживает здоровье и психологическую устойчивость команды.",
        category = ModuleCategory.CREW,
        buildCostAlloy = 55,
        energyDelta = -8f,
        moraleDelta = 5f
    ),
    SCIENCE_LAB(
        title = "Научная лаборатория",
        shortCode = "LAB",
        description = "Генерирует очки науки для будущих орбитальных исследований.",
        category = ModuleCategory.INDUSTRY,
        buildCostAlloy = 60,
        energyDelta = -10f,
        scienceDelta = 10f
    ),
    DRONE_DOCK(
        title = "Дрон-док добычи",
        shortCode = "DRN",
        description = "Автономные дроны собирают сплав для строительства и апгрейдов.",
        category = ModuleCategory.INDUSTRY,
        buildCostAlloy = 50,
        energyDelta = -9f,
        alloyDelta = 14f
    ),
    SHIELD_GENERATOR(
        title = "Щитовой генератор",
        shortCode = "SHD",
        description = "Защищает обшивку от микрометеоритов и восстанавливает корпус.",
        category = ModuleCategory.DEFENSE,
        buildCostAlloy = 70,
        energyDelta = -12f,
        hullRegenDelta = 4f
    );

    fun outputMultiplier(level: Int): Float = when (level) {
        1 -> 1.0f
        2 -> 1.55f
        3 -> 2.15f
        else -> 1.0f
    }

    fun powerConsumptionMultiplier(level: Int): Float = when (level) {
        1 -> 1.0f
        2 -> 1.30f
        3 -> 1.65f
        else -> 1.0f
    }

    fun upgradeCostAlloy(currentLevel: Int): Int = when (currentLevel) {
        1 -> (buildCostAlloy * 1.15f).toInt()
        2 -> (buildCostAlloy * 1.65f).toInt()
        else -> 0
    }

    fun refundOnDemolish(currentLevel: Int): Int {
        val totalInvested = when (currentLevel) {
            1 -> buildCostAlloy
            2 -> buildCostAlloy + upgradeCostAlloy(1)
            3 -> buildCostAlloy + upgradeCostAlloy(1) + upgradeCostAlloy(2)
            else -> buildCostAlloy
        }
        return (totalInvested * 0.5f).toInt()
    }

    companion object {
        val buildableModules: List<ModuleType> = entries.filter { it.isBuildable }
    }
}
