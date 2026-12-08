package com.bovorstudio.aetherstation.domain.model

data class Scenario(
    val id: String,
    val title: String,
    val orbitLabel: String,
    val description: String,
    val difficultyStars: Int,
    val difficultyLabel: String,
    val horizonColorHex: Long,
    val solarEfficiency: Float,
    val alloyOutputMultiplier: Float = 1.0f,
    val waterOutputMultiplier: Float = 1.0f,
    val hazardIntervalSols: Int = 5,
    val targetSols: Int,
    val targetCrew: Int,
    val targetTechs: Int = 0,
    val startingAlloy: Float,
    val startingOxygen: Float,
    val startingWater: Float,
    val startingFood: Float,
    val startingScience: Float,
    val startingMorale: Float,
    val startingCrew: Int,
    val startingEnergyStorage: Float
)

object ScenarioCatalog {
    val EARTH_HORIZON = Scenario(
        id = "earth_horizon",
        title = "Горизонт-1",
        orbitLabel = "Низкая орбита Земли",
        description = "Первая автономная станция Bovor Studio. Стабильный солнечный поток и мягкие условия для освоения управления комплексом.",
        difficultyStars = 1,
        difficultyLabel = "Стандарт",
        horizonColorHex = 0xFF38BDF8,
        solarEfficiency = 1.0f,
        alloyOutputMultiplier = 1.0f,
        waterOutputMultiplier = 1.0f,
        hazardIntervalSols = 5,
        targetSols = 20,
        targetCrew = 18,
        targetTechs = 2,
        startingAlloy = 130f,
        startingOxygen = 180f,
        startingWater = 170f,
        startingFood = 165f,
        startingScience = 15f,
        startingMorale = 84f,
        startingCrew = 6,
        startingEnergyStorage = 60f
    )

    val MARS_ARES = Scenario(
        id = "mars_ares",
        title = "Арес-4",
        orbitLabel = "Орбита Марса",
        description = "Ослабленный солнечный свет (65%) и более частые потоки космической пыли компенсируются богатой орбитальной рудой (+15% сплава).",
        difficultyStars = 2,
        difficultyLabel = "Средняя",
        horizonColorHex = 0xFFEA580C,
        solarEfficiency = 0.65f,
        alloyOutputMultiplier = 1.15f,
        waterOutputMultiplier = 1.0f,
        hazardIntervalSols = 4,
        targetSols = 25,
        targetCrew = 20,
        targetTechs = 4,
        startingAlloy = 145f,
        startingOxygen = 165f,
        startingWater = 155f,
        startingFood = 150f,
        startingScience = 20f,
        startingMorale = 78f,
        startingCrew = 6,
        startingEnergyStorage = 55f
    )

    val EUROPA_CRYOSPHERE = Scenario(
        id = "europa_cryosphere",
        title = "Криосфера",
        orbitLabel = "Орбита Европы (Юпитер)",
        description = "Далеко от Солнца (эффективность солнечных панелей 35%) — критически важны термоядерные реакторы. Ледяные шлейфы дают +25% воды.",
        difficultyStars = 3,
        difficultyLabel = "Высокая",
        horizonColorHex = 0xFF06B6D4,
        solarEfficiency = 0.35f,
        alloyOutputMultiplier = 1.05f,
        waterOutputMultiplier = 1.25f,
        hazardIntervalSols = 4,
        targetSols = 30,
        targetCrew = 24,
        targetTechs = 5,
        startingAlloy = 175f,
        startingOxygen = 160f,
        startingWater = 200f,
        startingFood = 145f,
        startingScience = 25f,
        startingMorale = 75f,
        startingCrew = 6,
        startingEnergyStorage = 70f
    )

    val ASTEROID_FRONTIER = Scenario(
        id = "asteroid_frontier",
        title = "Фронтир-IX",
        orbitLabel = "Пояс астероидов",
        description = "Хардкорная экспедиция с частыми метеоритными потоками (каждые 3 сола), но сверхбогатой добычей сплава (+35%). Без щитов не выжить!",
        difficultyStars = 4,
        difficultyLabel = "Хардкор",
        horizonColorHex = 0xFF8B5CF6,
        solarEfficiency = 0.50f,
        alloyOutputMultiplier = 1.35f,
        waterOutputMultiplier = 0.90f,
        hazardIntervalSols = 3,
        targetSols = 35,
        targetCrew = 24,
        targetTechs = 6,
        startingAlloy = 190f,
        startingOxygen = 155f,
        startingWater = 145f,
        startingFood = 140f,
        startingScience = 30f,
        startingMorale = 74f,
        startingCrew = 6,
        startingEnergyStorage = 65f
    )

    val all: List<Scenario> = listOf(
        EARTH_HORIZON,
        MARS_ARES,
        EUROPA_CRYOSPHERE,
        ASTEROID_FRONTIER
    )

    fun byId(id: String): Scenario = all.find { it.id == id } ?: EARTH_HORIZON
}
