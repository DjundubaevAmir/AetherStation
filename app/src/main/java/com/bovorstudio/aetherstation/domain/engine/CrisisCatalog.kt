package com.bovorstudio.aetherstation.domain.engine

import com.bovorstudio.aetherstation.domain.model.CrisisCategory
import com.bovorstudio.aetherstation.domain.model.CrisisChoice
import com.bovorstudio.aetherstation.domain.model.CrisisEffect
import com.bovorstudio.aetherstation.domain.model.CrisisEvent

/**
 * Full catalog of 20 narrative orbital crisis events with tactical choices and consequences.
 */
object CrisisCatalog {
    val all: List<CrisisEvent> = listOf(
        CrisisEvent(
            id = "solar_flare_x",
            title = "Солнечная вспышка класса X",
            category = CrisisCategory.HAZARD,
            description = "Датчики фиксируют корональный выброс. Через несколько минут волна радиации накроет орбиту станции.",
            minSol = 3,
            choices = listOf(
                CrisisChoice(
                    id = "redirect_shields",
                    label = "Перегрузить энергоконтур защиты",
                    effectPreview = "-25 ⚡ · +10 🔬 · корпус цел",
                    requiredEnergy = 25f,
                    effect = CrisisEffect(energyDelta = -25f, scienceDelta = 10f),
                    outcomeLog = "Энергоконтур поглотил вспышку класса X, учёные сняли редкую телеметрию (+10 🔬)."
                ),
                CrisisChoice(
                    id = "take_hit",
                    label = "Укрыть экипаж в ядре и принять удар",
                    effectPreview = "-14% 🛡️ · -12% прочн. отсека",
                    effect = CrisisEffect(hullDelta = -14f, moduleDamage = 12f, moraleDelta = -3f),
                    outcomeLog = "Экипаж не пострадал, но солнечная вспышка повредила обшивку (-14% 🛡️)."
                )
            )
        ),
        CrisisEvent(
            id = "micrometeor_swarm",
            title = "Рой микрометеоритов",
            category = CrisisCategory.HAZARD,
            description = "Плотное облако обломков движется наперерез станции. Ремонтные дроны готовы к перехвату.",
            minSol = 4,
            choices = listOf(
                CrisisChoice(
                    id = "deploy_drones",
                    label = "Выпустить дронов-перехватчиков",
                    effectPreview = "-25 🔩 · без повреждений",
                    requiredAlloy = 25f,
                    effect = CrisisEffect(alloyDelta = -25f, moraleDelta = 3f),
                    outcomeLog = "Дроны отвели поток обломков от станции (-25 🔩, +3% морали)."
                ),
                CrisisChoice(
                    id = "seal_bulkheads",
                    label = "Загерметизировать внешние отсеки",
                    effectPreview = "-10% 🛡️ · -18% прочн. отсека",
                    effect = CrisisEffect(hullDelta = -10f, moduleDamage = 18f),
                    outcomeLog = "Обломки оставили вмятины на внешнем модуле (-10% 🛡️)."
                )
            )
        ),
        CrisisEvent(
            id = "coolant_leak",
            title = "Утечка контура охлаждения",
            category = CrisisCategory.SYSTEM,
            description = "В магистрали терморегуляции обнаружена микротрещина. Температура в технических коридорах растёт.",
            minSol = 3,
            choices = listOf(
                CrisisChoice(
                    id = "flush_water",
                    label = "Экстренная промывка контура",
                    effectPreview = "-30 💧 · +8% прочн. всех отсеков",
                    requiredWater = 30f,
                    effect = CrisisEffect(waterDelta = -30f, repairAllModules = 8f),
                    outcomeLog = "Контур охлаждения стабилизирован промывкой (-30 💧)."
                ),
                CrisisChoice(
                    id = "weld_patch",
                    label = "Заварить магистраль сплавом",
                    effectPreview = "-20 🔩 · без потерь воды",
                    requiredAlloy = 20f,
                    effect = CrisisEffect(alloyDelta = -20f),
                    outcomeLog = "Инженеры установили титановую заплатку (-20 🔩)."
                ),
                CrisisChoice(
                    id = "throttle_power",
                    label = "Сбросить давление и переждать",
                    effectPreview = "-20 ⚡ · -6% морали",
                    effect = CrisisEffect(energyDelta = -20f, moraleDelta = -6f),
                    outcomeLog = "Перегрев вызвал дискомфорт экипажа и просадку батарей."
                )
            )
        ),
        CrisisEvent(
            id = "distress_beacon",
            title = "Сигнал бедствия с орбиты",
            category = CrisisCategory.CONTACT,
            description = "Перехвачен маяк спасательной капсулы частной экспедиции. На борту двое специалистов с ценными данными.",
            minSol = 4,
            choices = listOf(
                CrisisChoice(
                    id = "rescue_pod",
                    label = "Принять капсулу на стыковочный шлюз",
                    effectPreview = "+2 👥 · +25 🔬 · +10% 🧠 · -20 🌱",
                    requiredFood = 20f,
                    effect = CrisisEffect(crewDelta = 2, scienceDelta = 25f, moraleDelta = 10f, foodDelta = -20f),
                    outcomeLog = "Спасённые инженеры присоединились к станции и передали архивы (+2 👥, +25 🔬)."
                ),
                CrisisChoice(
                    id = "relay_coords",
                    label = "Передать координаты ближайшему фрегату",
                    effectPreview = "-4% морали · без затрат",
                    effect = CrisisEffect(moraleDelta = -4f),
                    outcomeLog = "Координаты переданы спасателям, экипаж озабочен задержкой помощи."
                )
            )
        ),
        CrisisEvent(
            id = "hydro_fungus",
            title = "Споры в гидропонике",
            category = CrisisCategory.SYSTEM,
            description = "Биологи обнаружили агрессивный грибок на одном из ярусов гидропонной фермы.",
            minSol = 5,
            choices = listOf(
                CrisisChoice(
                    id = "biofilter_treat",
                    label = "Синтезировать целевой биофильтр",
                    effectPreview = "-18 🔬 · +15 🌱 (урожай спасён)",
                    requiredScience = 18f,
                    effect = CrisisEffect(scienceDelta = -18f, foodDelta = 15f, moraleDelta = 4f),
                    outcomeLog = "Новый биофильтр полностью уничтожил споры и повысил урожай (+15 🌱)."
                ),
                CrisisChoice(
                    id = "burn_crop",
                    label = "Изолировать и списать заражённый ярус",
                    effectPreview = "-35 🌱 · угроза снята",
                    effect = CrisisEffect(foodDelta = -35f),
                    outcomeLog = "Заражённая секция стерилизована ценой части запасов (-35 🌱)."
                )
            )
        ),
        CrisisEvent(
            id = "nav_ai_glitch",
            title = "Сбой ИИ-навигатора",
            category = CrisisCategory.SYSTEM,
            description = "Бортовой автопилот начал выдавать ложные импульсы коррекции орбиты.",
            minSol = 3,
            choices = listOf(
                CrisisChoice(
                    id = "diagnostic_power",
                    label = "Запустить глубокую самодиагностику",
                    effectPreview = "-20 ⚡ · +15 🔬",
                    requiredEnergy = 20f,
                    effect = CrisisEffect(energyDelta = -20f, scienceDelta = 15f),
                    outcomeLog = "Ошибка устранена, а патч ИИ дал прирост научных данных (+15 🔬)."
                ),
                CrisisChoice(
                    id = "manual_reboot",
                    label = "Жёсткая перезагрузка вручную",
                    effectPreview = "-8% 🛡️ · -5% морали",
                    effect = CrisisEffect(hullDelta = -8f, moraleDelta = -5f),
                    outcomeLog = "Ручной манёвр удержал орбиту, но вызвал перегрузку ферм (-8% 🛡️)."
                )
            )
        ),
        CrisisEvent(
            id = "cargo_convoy",
            title = "Проходящий грузовой конвой",
            category = CrisisCategory.CONTACT,
            description = "Торговый транспорт вышел на связь и предлагает экстренный бартер ресурсов на орбите.",
            minSol = 2,
            choices = listOf(
                CrisisChoice(
                    id = "trade_alloy_for_life",
                    label = "Отдать 35 🔩 за 55 🌱 и 45 💧",
                    effectPreview = "-35 🔩 · +55 🌱 · +45 💧",
                    requiredAlloy = 35f,
                    effect = CrisisEffect(alloyDelta = -35f, foodDelta = 55f, waterDelta = 45f),
                    outcomeLog = "Конвой доставил свежую провизию и воду в обмен на сплав."
                ),
                CrisisChoice(
                    id = "trade_sci_for_alloy",
                    label = "Передать данные (25 🔬) за 65 🔩",
                    effectPreview = "-25 🔬 · +65 🔩",
                    requiredScience = 25f,
                    effect = CrisisEffect(scienceDelta = -25f, alloyDelta = 65f),
                    outcomeLog = "Торговцы высоко оценили орбитальную телеметрию (+65 🔩)."
                ),
                CrisisChoice(
                    id = "decline_convoy",
                    label = "Пожелать счастливого пути",
                    effectPreview = "+2% морали (свежие новости)",
                    effect = CrisisEffect(moraleDelta = 2f),
                    outcomeLog = "Конвой передал свежую почту с Земли (+2% морали)."
                )
            )
        ),
        CrisisEvent(
            id = "crew_fatigue",
            title = "Накопленная усталость смены",
            category = CrisisCategory.CREW,
            description = "Несколько недель в невесомости сказываются: экипаж просит снизить темп работ.",
            minSol = 5,
            choices = listOf(
                CrisisChoice(
                    id = "extra_rations",
                    label = "Устроить праздничный ужин и отдых",
                    effectPreview = "-25 🌱 · +14% 🧠",
                    requiredFood = 25f,
                    effect = CrisisEffect(foodDelta = -25f, moraleDelta = 14f),
                    outcomeLog = "Праздничный ужин вернул бодрость экипажу (+14% морали)."
                ),
                CrisisChoice(
                    id = "keep_schedule",
                    label = "Сохранить жёсткий график дежурств",
                    effectPreview = "+15 🔩 · -9% 🧠",
                    effect = CrisisEffect(alloyDelta = 15f, moraleDelta = -9f),
                    outcomeLog = "План по сплаву перевыполнен, но усталость снизила мораль (-9%)."
                )
            )
        ),
        CrisisEvent(
            id = "derelict_satellite",
            title = "Обломки древнего спутника",
            category = CrisisCategory.CONTACT,
            description = "Рядом дрейфует списанный исследовательский зонд с неповреждённой титановой рамой.",
            minSol = 2,
            choices = listOf(
                CrisisChoice(
                    id = "salvage_probe",
                    label = "Разобрать зонд на сплав и платы",
                    effectPreview = "+45 🔩 · +12 🔬 · -6% 🛡️",
                    effect = CrisisEffect(alloyDelta = 45f, scienceDelta = 12f, hullDelta = -6f),
                    outcomeLog = "Спутник успешно разобран (+45 🔩, +12 🔬), получены лёгкие царапины обшивки."
                ),
                CrisisChoice(
                    id = "scan_only",
                    label = "Только просканировать с дистанции",
                    effectPreview = "+18 🔬 · безопасно",
                    effect = CrisisEffect(scienceDelta = 18f),
                    outcomeLog = "Дистанционное сканирование дало ценные данные (+18 🔬)."
                )
            )
        ),
        CrisisEvent(
            id = "zero_g_breakthrough",
            title = "Научный прорыв в невесомости",
            category = CrisisCategory.SCIENCE,
            description = "В лаборатории удалось вырастить идеальный кристалл сверхпроводника, но требуется дополнительный материал.",
            minSol = 4,
            choices = listOf(
                CrisisChoice(
                    id = "fund_experiment",
                    label = "Выделить сплав на продолжение опыта",
                    effectPreview = "-25 🔩 · +42 🔬 · +5% 🧠",
                    requiredAlloy = 25f,
                    effect = CrisisEffect(alloyDelta = -25f, scienceDelta = 42f, moraleDelta = 5f),
                    outcomeLog = "Эксперимент стал сенсацией (+42 🔬, +5% морали)!"
                ),
                CrisisChoice(
                    id = "log_baseline",
                    label = "Ограничиться текущими измерениями",
                    effectPreview = "+16 🔬 · без затрат",
                    effect = CrisisEffect(scienceDelta = 16f),
                    outcomeLog = "Базовые результаты кристаллизации зафиксированы (+16 🔬)."
                )
            )
        ),
        CrisisEvent(
            id = "habitat_overheat",
            title = "Перегрев жилого сектора",
            category = CrisisCategory.CREW,
            description = "Вышла из строя заслонка вентиляции — в жилых каютах резко повысилась влажность и температура.",
            minSol = 6,
            choices = listOf(
                CrisisChoice(
                    id = "boost_o2_vent",
                    label = "Продуть отсеки резервным O₂",
                    effectPreview = "-25 💨 · +6% 🧠",
                    effect = CrisisEffect(oxygenDelta = -25f, moraleDelta = 6f),
                    outcomeLog = "Климат в каютах быстро восстановлен (-25 💨, +6% морали)."
                ),
                CrisisChoice(
                    id = "slow_repair",
                    label = "Чинить поэтапно без расхода O₂",
                    effectPreview = "-7% 🧠 · -8% прочн. отсека",
                    effect = CrisisEffect(moraleDelta = -7f, moduleDamage = 8f),
                    outcomeLog = "Экипаж провёл тяжёлую смену в душных каютах."
                )
            )
        ),
        CrisisEvent(
            id = "orbital_flu",
            title = "Вирусная простуда на борту",
            category = CrisisCategory.CREW,
            description = "После последней стыковки среди техников распространился лёгкий респираторный вирус.",
            minSol = 7,
            choices = listOf(
                CrisisChoice(
                    id = "med_protocol",
                    label = "Развернуть карантин и усиленный паёк",
                    effectPreview = "-20 💧 · -15 🌱 · +5% 🧠",
                    requiredWater = 20f,
                    requiredFood = 15f,
                    effect = CrisisEffect(waterDelta = -20f, foodDelta = -15f, moraleDelta = 5f),
                    outcomeLog = "Карантин быстро остановил вспышку болезни."
                ),
                CrisisChoice(
                    id = "continue_duty",
                    label = "Ограничиться масочным режимом",
                    effectPreview = "-10% 🧠 · -10 🔬",
                    effect = CrisisEffect(moraleDelta = -10f, scienceDelta = -10f),
                    outcomeLog = "Несколько дней работы шли в замедленном темпе."
                )
            )
        ),
        CrisisEvent(
            id = "magnetic_anomaly",
            title = "Аномалия магнитного поля",
            category = CrisisCategory.SCIENCE,
            description = "Станция входит в редкий карман заряженных частиц — можно подзарядить батареи или записать спектр.",
            minSol = 5,
            choices = listOf(
                CrisisChoice(
                    id = "harvest_charge",
                    label = "Перенаправить индукцию в батареи",
                    effectPreview = "+50 ⚡ · -4% 🛡️",
                    effect = CrisisEffect(energyDelta = 50f, hullDelta = -4f),
                    outcomeLog = "Батареи станции мгновенно пополнились от магнитной индукции (+50 ⚡)."
                ),
                CrisisChoice(
                    id = "study_spectrum",
                    label = "Собрать спектральные замеры",
                    effectPreview = "+28 🔬 · безопасно",
                    effect = CrisisEffect(scienceDelta = 28f),
                    outcomeLog = "Уникальные данные магнитной аномалии записаны (+28 🔬)."
                )
            )
        ),
        CrisisEvent(
            id = "private_tourist",
            title = "Запрос частного космотуриста",
            category = CrisisCategory.CONTACT,
            description = "Корпорация предлагает щедрый грант сплавом за двухдневную экскурсию VIP-гостя на борту.",
            minSol = 6,
            choices = listOf(
                CrisisChoice(
                    id = "accept_vip",
                    label = "Принять гостя и получить грант",
                    effectPreview = "+55 🔩 · -20 💨 · -20 🌱 · -4% 🧠",
                    effect = CrisisEffect(alloyDelta = 55f, oxygenDelta = -20f, foodDelta = -20f, moraleDelta = -4f),
                    outcomeLog = "Грант зачислен на склады (+55 🔩), хотя экипаж устал от фотосессий."
                ),
                CrisisChoice(
                    id = "reject_vip",
                    label = "Отказать — станция не отель",
                    effectPreview = "+6% 🧠 (уважение экипажа)",
                    effect = CrisisEffect(moraleDelta = 6f),
                    outcomeLog = "Экипаж одобрил принципиальность командования (+6% морали)."
                )
            )
        ),
        CrisisEvent(
            id = "pipe_crystallization",
            title = "Кристаллизация водопровода",
            category = CrisisCategory.SYSTEM,
            description = "Минеральные отложения сузили просвет в главном коллекторе водоочистки.",
            minSol = 8,
            choices = listOf(
                CrisisChoice(
                    id = "thermal_pulse",
                    label = "Очистить импульсным прогревом",
                    effectPreview = "-22 ⚡ · +20 💧",
                    requiredEnergy = 22f,
                    effect = CrisisEffect(energyDelta = -22f, waterDelta = 20f),
                    outcomeLog = "Трубопровод полностью очищен, высвобождено +20 💧."
                ),
                CrisisChoice(
                    id = "replace_valve",
                    label = "Заменить секцию клапана вручную",
                    effectPreview = "-18 🔩 · +10% прочн. отсеков",
                    requiredAlloy = 18f,
                    effect = CrisisEffect(alloyDelta = -18f, repairAllModules = 10f),
                    outcomeLog = "Установлены новые титановые клапаны (-18 🔩)."
                ),
                CrisisChoice(
                    id = "ignore_pipes",
                    label = "Отложить чистку",
                    effectPreview = "-30 💧 · -10% прочн. отсека",
                    effect = CrisisEffect(waterDelta = -30f, moduleDamage = 10f),
                    outcomeLog = "Прорыв уплотнителя привёл к потере части запасов воды (-30 💧)."
                )
            )
        ),
        CrisisEvent(
            id = "lost_scout_drone",
            title = "Возвращение потерянного дрона",
            category = CrisisCategory.CONTACT,
            description = "На радаре появился пропавший полгода назад автоматический разведчик с образцами руды и микросхемами.",
            minSol = 5,
            choices = listOf(
                CrisisChoice(
                    id = "dock_drone",
                    label = "Захватить манипулятором и выгрузить груз",
                    effectPreview = "+35 🔩 · +20 🔬",
                    effect = CrisisEffect(alloyDelta = 35f, scienceDelta = 20f),
                    outcomeLog = "Дрон пристыкован: получены редкие образцы (+35 🔩, +20 🔬)!"
                ),
                CrisisChoice(
                    id = "reprogram_repair",
                    label = "Перепрошить дрон на ремонт обшивки",
                    effectPreview = "+15% 🛡️ · +15% прочн. отсеков",
                    effect = CrisisEffect(hullDelta = 15f, repairAllModules = 15f),
                    outcomeLog = "Дрон-ремонтник восстановил обшивку и отсеки (+15% 🛡️)."
                )
            )
        ),
        CrisisEvent(
            id = "station_anniversary",
            title = "Юбилей запуска станции",
            category = CrisisCategory.CREW,
            description = "На Земле отмечают годовщину программы Bovor Studio. Центр управления передаёт поздравления и бонусный контейнер.",
            minSol = 9,
            choices = listOf(
                CrisisChoice(
                    id = "open_celebration",
                    label = "Провести прямой эфир и открыть посылки",
                    effectPreview = "+12% 🧠 · +30 🌱 · +20 🔩",
                    effect = CrisisEffect(moraleDelta = 12f, foodDelta = 30f, alloyDelta = 20f),
                    outcomeLog = "Прямой эфир с Землёй вдохновил всю команду (+12% морали, +30 🌱, +20 🔩)!"
                ),
                CrisisChoice(
                    id = "science_broadcast",
                    label = "Посвятить эфир научной лекции для студентов",
                    effectPreview = "+8% 🧠 · +30 🔬",
                    effect = CrisisEffect(moraleDelta = 8f, scienceDelta = 30f),
                    outcomeLog = "Университеты перечислили исследовательский грант (+30 🔬, +8% морали)."
                )
            )
        ),
        CrisisEvent(
            id = "comet_perihelion",
            title = "Прохождение ледяной кометы",
            category = CrisisCategory.SCIENCE,
            description = "В пределах досягаемости дронов проходит хвост кометы — богатый источник чистого льда и органики.",
            minSol = 7,
            choices = listOf(
                CrisisChoice(
                    id = "harvest_ice",
                    label = "Отправить дронов за кометным льдом",
                    effectPreview = "-15 ⚡ · +70 💧 · +30 💨",
                    requiredEnergy = 15f,
                    effect = CrisisEffect(energyDelta = -15f, waterDelta = 70f, oxygenDelta = 30f),
                    outcomeLog = "Резервуары пополнены чистейшим кометным льдом (+70 💧, +30 💨)!"
                ),
                CrisisChoice(
                    id = "sample_organics",
                    label = "Собрать пробы кометной органики",
                    effectPreview = "+35 🔬 · +25 🌱",
                    effect = CrisisEffect(scienceDelta = 35f, foodDelta = 25f),
                    outcomeLog = "Анализ органики дал рывок науке и биосфере (+35 🔬, +25 🌱)."
                )
            )
        ),
        CrisisEvent(
            id = "telemetry_desync",
            title = "Рассинхронизация датчиков O₂",
            category = CrisisCategory.SYSTEM,
            description = "Часть сенсоров показывает ложную утечку воздуха, что вызывает тревогу в ночной смене.",
            minSol = 4,
            choices = listOf(
                CrisisChoice(
                    id = "calibrate_sensors",
                    label = "Перекалибровать датчики силами учёных",
                    effectPreview = "-12 🔬 · +6% 🧠 · +15 💨",
                    requiredScience = 12f,
                    effect = CrisisEffect(scienceDelta = -12f, moraleDelta = 6f, oxygenDelta = 15f),
                    outcomeLog = "Оптимизированная калибровка сэкономила кислород (+15 💨) и успокоила экипаж."
                ),
                CrisisChoice(
                    id = "ignore_alarm",
                    label = "Сбросить предупреждение вручную",
                    effectPreview = "-6% 🧠 · -15 💨",
                    effect = CrisisEffect(moraleDelta = -6f, oxygenDelta = -15f),
                    outcomeLog = "Ложные срабатывания клапанов стравили часть воздуха (-15 💨)."
                )
            )
        ),
        CrisisEvent(
            id = "rare_seeds_shipment",
            title = "Коллекционные семена биосферы",
            category = CrisisCategory.CREW,
            description = "Ботаник экипажа просит разрешение испытать экспериментальный сорт высокобелковой зелени.",
            minSol = 6,
            choices = listOf(
                CrisisChoice(
                    id = "grow_seeds",
                    label = "Выделить воду и энергию под теплицу",
                    effectPreview = "-20 💧 · +55 🌱 · +15 🔬 · +5% 🧠",
                    requiredWater = 20f,
                    effect = CrisisEffect(waterDelta = -20f, foodDelta = 55f, scienceDelta = 15f, moraleDelta = 5f),
                    outcomeLog = "Экспериментальный урожай превзошёл ожидания (+55 🌱, +15 🔬)!"
                ),
                CrisisChoice(
                    id = "store_archive",
                    label = "Отправить семена в криоархив",
                    effectPreview = "+12 🔬 · без риска",
                    effect = CrisisEffect(scienceDelta = 12f),
                    outcomeLog = "Образцы каталогизированы в биобанке станции (+12 🔬)."
                )
            )
        )
    )

    fun pickNextEvent(currentSol: Int, seenIds: Set<String>): CrisisEvent? {
        val eligibleUnseen = all.filter { it.minSol <= currentSol && it.id !in seenIds }
        val pool = eligibleUnseen.ifEmpty { all.filter { it.minSol <= currentSol } }
        if (pool.isEmpty()) return null
        val index = (currentSol * 7 + seenIds.size * 3) % pool.size
        return pool[index]
    }
}
