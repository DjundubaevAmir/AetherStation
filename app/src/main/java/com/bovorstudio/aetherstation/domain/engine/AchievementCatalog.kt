package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.Achievement
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.StationTopology

object AchievementCatalog {
    val all: List<Achievement> = listOf(
        Achievement("first_launch", "Первый рубеж", "Продержаться на орбите 5 солов.", "S05", 0xFF38BDF8),
        Achievement("builder_novice", "Орбитальный архитектор", "Разместить 8 или более отсеков на станции.", "BLD", 0xFF22D3EE),
        Achievement("full_station", "Полный комплект", "Застроить все 13 орбитальных слотов станции.", "MAX", 0xFFF59E0B),
        Achievement("power_tycoon", "Энергетический магнат", "Достичь чистого профицита энергии ≥ +30 ⚡.", "PWR", 0xFFF59E0B),
        Achievement("max_upgrade", "Вершина инженерии", "Модернизировать любой отсек до 3-го уровня.", "LV3", 0xFFA78BFA),
        Achievement("self_sustained", "Замкнутая биосфера", "Удерживать плюсовой баланс O₂, H₂O и Еды при 12+ экипажа.", "BIO", 0xFF10B981),
        Achievement("crisis_manager", "Антикризисный штаб", "Успешно разрешить 3 кризисных события за экспедицию.", "CRS", 0xFFEF4444),
        Achievement("iron_shield", "Железный щит", "Иметь активный Щитовой генератор и корпус ≥ 90% на 12+ соле.", "SHD", 0xFF60A5FA),
        Achievement("science_pioneer", "Пионер науки", "Открыть 4 технологии в одной экспедиции.", "SC4", 0xFFA78BFA),
        Achievement("orbit_genius", "Гений орбиты", "Открыть 8 или более технологий в одной экспедиции.", "SC8", 0xFFA78BFA),
        Achievement("hyper_beacon", "Маяк человечества", "Исследовать «Гиперпространственный маяк».", "BCN", 0xFF22D3EE),
        Achievement("orbit_metropolis", "Орбитальный мегаполис", "Достичь численности экипажа 24+ человек.", "C24", 0xFF38BDF8),
        Achievement("earth_victor", "Хозяин Горизонта", "Победить в сценарии «Горизонт-1» (Земля).", "V-E", 0xFF10B981),
        Achievement("mars_victor", "Покоритель Марса", "Победить в сценарии «Арес-4» (Марс).", "V-M", 0xFFEA580C),
        Achievement("deep_space_legend", "Легенда дальнего космоса", "Победить на Европе («Криосфера») или в Поясе астероидов.", "LEG", 0xFF8B5CF6)
    )

    fun evaluateUnlockedIds(state: StationState): Set<String> {
        val unlocked = mutableSetOf<String>()
        if (state.currentSol >= 5) unlocked += "first_launch"
        if (state.modules.size >= 8) unlocked += "builder_novice"
        if (state.modules.size >= StationTopology.TOTAL_SLOTS) unlocked += "full_station"
        if (state.deltas.energyNet >= 30f) unlocked += "power_tycoon"
        if (state.modules.any { !it.isCore && it.level >= 3 }) unlocked += "max_upgrade"
        if (state.crewCount >= 12 &&
            state.deltas.oxygenDelta >= 0f &&
            state.deltas.waterDelta >= 0f &&
            state.deltas.foodDelta >= 0f
        ) {
            unlocked += "self_sustained"
        }
        if (state.crisesResolved >= 3) unlocked += "crisis_manager"
        if (state.currentSol >= 12 &&
            state.hullIntegrity >= 90f &&
            state.modules.any { it.type == ModuleType.SHIELD_GENERATOR && it.isPowered }
        ) {
            unlocked += "iron_shield"
        }
        if (state.researchedTechIds.size >= 4) unlocked += "science_pioneer"
        if (state.researchedTechIds.size >= 8) unlocked += "orbit_genius"
        if (TechCatalog.TECH_HYPER_BEACON in state.researchedTechIds) unlocked += "hyper_beacon"
        if (state.crewCount >= 24) unlocked += "orbit_metropolis"

        if (state.status == GameStatus.VICTORY) {
            when (state.scenario.id) {
                ScenarioCatalog.EARTH_HORIZON.id -> unlocked += "earth_victor"
                ScenarioCatalog.MARS_ARES.id -> unlocked += "mars_victor"
                ScenarioCatalog.EUROPA_CRYOSPHERE.id,
                ScenarioCatalog.ASTEROID_FRONTIER.id -> unlocked += "deep_space_legend"
            }
        }
        return unlocked
    }

    fun byId(id: String): Achievement? = all.find { it.id == id }
}
