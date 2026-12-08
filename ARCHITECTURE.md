# ARCHITECTURE.md — AetherStation

> **Студия:** Bovor Studio  
> **Авторы (дуо):** Джундубаев Амир, Таубаев Бекзат  
> **Пакет (`applicationId`):** `com.bovorstudio.aetherstation`  
> **Текущий этап:** Срез 1 (MVP — каркас, иконка, Splash Screen, 1 сценарий, базовый `SimulationEngine`, игровой экран с Canvas-картой и HUD)

---

## Общий обзор архитектуры

Приложение строится по принципам **Clean Architecture + MVVM + UDF (Unidirectional Data Flow)** с чётким разделением на независимые слои:

- **`domain`** — чистый Kotlin без зависимостей от Android SDK: игровые модели (`StationState`, `ModuleType`, `StationModule`, `Scenario`, `ResourceSnapshot`) и детерминированный движок симуляции (`SimulationEngine`). Легко покрывается быстрыми JUnit-тестами.
- **`ui`** — декларативный интерфейс на **Jetpack Compose + Material 3**: дизайн-система *Orbital Tactical HUD*, кастомная графика на **Compose Canvas**, экраны (`SplashScreen`, `GameScreen`) и `ViewModel` с `StateFlow`.
- **`data`** *(запланирован в Срезе 2)* — постоянное хранение через **Room (SQLite) + KSP** (профили командиров, 3 слота сохранений, достижения, рекорды) и **Jetpack DataStore** (настройки).

---

## Журнал реализованных шагов

### Шаг 1. Базовый каркас Android Studio проекта и идентичность приложения

**Архитектурные решения:**
- Использована связка **Gradle 9.6.0 + AGP 9.4.1 + Kotlin 2.2.10** (со встроенной поддержкой Kotlin в AGP 9, без устаревшего плагина `org.jetbrains.kotlin.android` и без `kapt`).
- Управление зависимостями централизовано через Version Catalog (`gradle/libs.versions.toml`).
- В первом срезе (MVP) подключены только необходимые библиотеки Compose, Material 3, Navigation Compose, Core SplashScreen, Coroutines и JUnit — подключение Room/KSP/DataStore вынесено в Срез 2, чтобы сохранить минимальный и быстрый контур сборки MVP.
- Настроена уникальная идентичность по пп. 2.2–2.3 ТЗ: `applicationId = "com.bovorstudio.aetherstation"`, системная тема заставки `Theme.AetherStation.Starting` и полностью оригинальная векторная адаптивная иконка станции.

**Добавленные файлы:**
- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `local.properties`, `.gitignore` — корневая конфигурация проекта.
- `gradle/libs.versions.toml` — каталог версий и зависимостей.
- `gradle/wrapper/gradle-wrapper.properties` — привязка к Gradle 9.6.0.
- `app/build.gradle.kts`, `app/proguard-rules.pro` — конфигурация Android-модуля (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`).
- `app/src/main/AndroidManifest.xml` — точка входа `MainActivity` и `AetherApplication`, привязка иконки и темы заставки.
- `app/src/main/res/values/{strings,colors,themes}.xml` — строковые ресурсы, фон `#070B14`, тема `Theme.AetherStation.Starting` (AndroidX SplashScreen API).
- `app/src/main/res/drawable/ic_launcher_{background,foreground,monochrome}.xml` — оригинальная векторная иконка орбитальной станции `AetherStation`.
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher{_round}.xml` — адаптивные иконки лаунчера.

---

### Шаг 2. Доменный слой: модели станции, 1 сценарий и базовый `SimulationEngine`

**Архитектурные решения:**
- Весь доменный слой написан на **чистом Kotlin** без зависимостей от Android SDK (`android.*`), что обеспечивает детерминированность симуляции и мгновенное выполнение JUnit-тестов на JVM.
- Спроектирована радиально-орбитальная топология станции `StationTopology` из **13 слотов**: центральное Командное ядро (`0`), внутреннее кольцо (`1..6`, доступно сразу) и внешнее кольцо (`7..12`, разблокируется при наличии смежного модуля во внутреннем кольце).
- Разделены **живой предпросмотр баланса** (`calculateDeltas`) и **тик нового сола** (`advanceSol`), благодаря чему HUD в реальном времени показывает точные прогнозируемые дельты (`+ / -` за сол) сразу после постройки, апгрейда или отключения любого модуля.
- Все действия игрока (`buildModule`, `upgradeModule`, `toggleModulePower`, `repairModule`, `demolishModule`) возвращают типобезопасный `sealed interface ActionResult` (`Success` / `Failure`) с человекочитаемым объяснением ошибки.

**Добавленные файлы и модели:**
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/ModuleType.kt` — `ModuleCategory` и `ModuleType` (Командное ядро + 10 строительных отсеков с формулами масштабирования выработки, потребления энергии, стоимости апгрейдов ур. 1–3 и 50% возврата при демонтаже).
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/StationModule.kt` — модель экземпляра модуля в слоте (`slotIndex`, `level`, `healthPercent`, `isPowered`, вычисляемые `effectiveFactor`, `upgradeCostAlloy`, `repairCostAlloy`, `crewCapacity`).
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/Scenario.kt` — модель `Scenario` и каталог `ScenarioCatalog` со сценарием MVP **`EARTH_HORIZON` («Горизонт-1» — Низкая орбита Земли, цель: 20 солов и экипаж ≥ 18 чел.)**.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/StationState.kt` — полный иммутабельный снимок состояния станции (`StationState`, `ResourceDelta`, `LogEntry`, `LogSeverity`, `GameStatus`) и граф топологии `StationTopology`.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/engine/SimulationEngine.kt` — базовый игровой движок: инициализация стартовой станции, расчёт энергобаланса и батарей, потребление ресурсов экипажем, влияние морали на КПД, периодические микрометеоритные потоки (с защитой от щитов), прибытие шаттлов экипажа каждые 4 сола, проверка условий победы и 3 типов поражения (кислород, мораль, корпус).

---

### Шаг 3. Дизайн-система *Orbital Tactical HUD* и Splash Screen `Bovor Studio`

**Архитектурные решения:**
- Создана единая тёмная научно-фантастическая тема Material 3 (`AetherStationTheme`) с глубоким космическим фоном (`#060A14`), панелями телеметрии (`#0E1729`) и семантическими акцентами (`Cyan`, `Emerald`, `Amber`, `Crimson`, `Violet`).
- Для числовых метрик HUD использованы моноширинные табличные цифры (`fontFeatureSettings = "tnum"`), чтобы показатели ресурсов не смещались при обновлении каждого сола.
- Реализован брендированный `SplashScreen` с логотипом **Bovor Studio** (п. 2.3 ТЗ): вращающаяся орбитальная дуга со спутником, пульсирующее гексагональное ядро станции на `Compose Canvas`, индикатор инициализации телеметрии и титры авторов. Нажатие на экран позволяет пропустить заставку без задержки.

**Добавленные файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/ui/theme/Color.kt` — цветовая палитра `AetherColors`.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/theme/Type.kt` — типографика `AetherTypography`.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/theme/Theme.kt` — `AetherStationTheme`.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/splash/SplashScreen.kt` — анимированная заставка студии `Bovor Studio`.

---

### Шаг 4. Игровой экран MVP: интерактивная Canvas-карта, HUD телеметрии, навигация

**Архитектурные решения:**
- Реализован однонаправленный поток состояния (**MVVM + UDF**): `GameViewModel` хранит `StateFlow<GameUiState>` и управляет корутиной автоматической симуляции (`Пауза` / `1×` / `2×`) + ручным шагом `+1 СОЛ`.
- `StationMapCanvas` отрисовывает всю 13-слотовую орбитальную станцию на **Compose Canvas** с точным hit-test касаний, звёздным фоном, горизонтом Земли, анимированными импульсами энергии по активным шлюзам, дугами целостности (HP) вокруг каждого отсека и подписями через `TextMeasurer`.
- Контекстные `ModalBottomSheet` разделяют сценарий **постройки нового отсека** (с фильтрацией по 5 категориям) и **управления построенным отсеком** (апгрейд Lvl 1→3, переключение питания, ремонт, демонтаж с 50% возвратом сплава).
- В верхнюю панель HUD добавлена кнопка `Info` с базовым диалогом **«О приложении»** (`Bovor Studio`, авторы Джундубаев Амир и Таубаев Бекзат, версия и `applicationId` — в следующих срезах вырастет в полноценный экран `AboutScreen`).
- Подключена навигация `AetherNavHost` (`Splash` → `Game` с очисткой backstack) и `MainActivity` с системным `installSplashScreen()` и `enableEdgeToEdge()`.

**Добавленные файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/game/GameViewModel.kt` — `GameViewModel`, `GameUiState`, `SimulationSpeed`.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/components/StationMapCanvas.kt` — интерактивная 2D-карта орбитальной станции на Compose Canvas.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/components/ResourceHudBar.kt` — верхний HUD миссии и 7 показателей телеметрии с дельтами.
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/game/GameScreen.kt` — игровой экран, лента бортжурнала, панель управления временем, модальные листы строительства/управления, диалоги финала и «О приложении».
- `app/src/main/java/com/bovorstudio/aetherstation/ui/navigation/AetherNavHost.kt` — граф навигации MVP (`splash` → `game`).
- `app/src/main/java/com/bovorstudio/aetherstation/AetherApplication.kt`, `MainActivity.kt` — инициализация приложения и Compose UI.

---

### Шаг 5. Юнит-тестирование `SimulationEngine` и проверка сборки MVP

**Архитектурные и инженерные решения:**
- Написан набор из **6 юнит-тестов** (`SimulationEngineTest`) для проверки ключевых инвариантов движка: стартовое состояние сценария «Горизонт-1», постройка отсеков и разблокировка внешнего кольца, отказ при строительстве на заблокированном слоте, апгрейд/переключение питания/демонтаж и защита Командного ядра, прибытие шаттлов и достижение победы (`GameStatus.VICTORY`), а также поражение при 3 солах без кислорода (`GameStatus.DEFEAT_OXYGEN`).
- Сгенерирован полноценный Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`) для Gradle 9.6.0.
- Решена платформенная особенность Windows с кириллическим путём папки проекта (`Курсовая`) и JBR OpenJDK 25: в `gradle.properties` добавлены `android.overridePathCheck=true` и `-Dfile.encoding=COMPAT`, чтобы `@argfile` тест-воркера Gradle 9.6 корректно читался нативным лаунчером `java.exe`.
- Подтверждена чистая сборка `:app:testDebugUnitTest` (6/6 тестов пройдены) и `:app:assembleDebug` (`app/build/outputs/apk/debug/app-debug.apk`).

**Добавленные файлы:**
- `app/src/test/java/com/bovorstudio/aetherstation/domain/engine/SimulationEngineTest.kt` — юнит-тесты игрового движка.
- `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` — Gradle Wrapper 9.6.0.

---

## Задел на следующие срезы

- **Срез 2 (Хранение и аккаунты):** подключение **Room (SQLite) + KSP** и **Jetpack DataStore** (профили командиров с SHA-256, 3 слота сохранений, автосохранение каждого сола, Зал славы, достижения).
- **Срез 3 (Глубина стратегии):** дерево из 12 технологий, 4 орбитальных сценария (Земля, Марс, Европа, Пояс астероидов), 20 сюжетных кризисных событий с выбором решений, графики телеметрии на Canvas, полноценный экран «О приложении» и Настройки.
- **Срез 4 (Релиз и сдача по ТЗ):** сборка Release APK, запуск на эмуляторе, снятие скриншотов и видеозаписи UX, `README.md` + GitHub Releases, отчёт `.docx` по стандартам Satbayev University и презентация `.pptx`.

---

### Шаг 6 (Срез 2). Подключение Room/KSP/DataStore и расширение доменного слоя

**Архитектурные решения:**
- В Gradle подключены **Room 2.7.2 + KSP 2.2.10-2.0.2** (`room.generateKotlin = true`), **Jetpack DataStore Preferences 1.1.7** и **Kotlinx Serialization JSON 1.8.1**.
- Доменный каталог сценариев расширен до всех **4 орбитальных кампаний**: «Горизонт-1» (Земля), «Арес-4» (Марс), «Криосфера» (Европа) и «Фронтир-IX» (Пояс астероидов) с индивидуальными модификаторами солнечности, добычи сплава, регенерации воды, частоты метеоритных потоков и цветами горизонта на Canvas.
- В `StationState` добавлена запись истории телеметрии (`telemetry: List<TelemetryPoint>`, до 30 солов) и задел под дерево технологий (`researchedTechIds`).
- Определены доменные контракты репозиториев (`AuthRepository`, `GameRepository`, `SettingsRepository`) для полной инверсии зависимостей между `ui`/`domain` и `data`.

**Добавленные/обновлённые файлы:**
- `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts` — подключение Room, KSP, DataStore, Serialization (`versionName = "0.5.0-slice2"`).
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/Scenario.kt` — 4 сценария с модификаторами орбит.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/TelemetryPoint.kt` — `@Serializable` снимок ресурсов сола.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/CommanderProfile.kt` — профиль командира, расчёт званий и 6 эмблем-аватаров.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/SaveSlotSummary.kt` — `SaveSlotSummary`, `HighScore`, `UserSettings`.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/engine/ScoreCalculator.kt` — расчёт итогового рейтинга экспедиции с множителем сложности орбиты.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/engine/SimulationEngine.kt` — учёт модификаторов всех 4 орбит и запись истории телеметрии.
- `app/src/main/java/com/bovorstudio/aetherstation/domain/repository/{AuthRepository,GameRepository,SettingsRepository}.kt` — интерфейсы слоя хранения.

---

### Шаг 7 (Срез 2). Слой данных: Room БД (7 таблиц), DataStore, SHA-256 и DI

**Архитектурные решения:**
- Спроектирована реляционная база данных **`AetherDatabase` (Room SQLite, version = 1)** сразу со всеми **7 таблицами** из спецификации (включая `researched_techs` и `unlocked_achievements` для бесшовного подключения в Срезе 3 без миграций): `commander_profiles`, `save_slots`, `station_modules`, `researched_techs`, `mission_logs`, `unlocked_achievements`, `high_scores`.
- Настроены внешние ключи `ForeignKey.CASCADE` — удаление слота автоматически очищает все его модули, технологии и бортжурнал.
- Операция `SaveSlotDao.saveFullSlot(...)` обёрнута в `@Transaction`, гарантируя атомарность автосохранения.
- Пароли аккаунтов командиров защищены криптографическим хешем **SHA-256 со случайной 16-байтной солью** (`PasswordHasher`) и проверкой через `MessageDigest.isEqual`.
- Сессия активного командира, последний открытый слот и пользовательские настройки хранятся реактивно в **Jetpack DataStore (`PreferencesManager`)**.
- Зависимости собираются в явном ручном контейнере **`AppContainer`**, инициализируемом в `AetherApplication` (прозрачный DI, простой для объяснения на защите).

**Добавленные файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/data/security/PasswordHasher.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/data/local/entity/Entities.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/data/local/dao/{CommanderDao,SaveSlotDao,ProgressDao}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/data/local/{AetherDatabase,PreferencesManager}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/data/mapper/GameMappers.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/data/repository/{AuthRepositoryImpl,GameRepositoryImpl,SettingsRepositoryImpl}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/di/AppContainer.kt` и обновлённый `AetherApplication.kt`.

---

### Шаг 8 (Срез 2). Новые экраны приложения: Auth, Home, Scenarios, Slots, Settings, About

**Архитектурные решения:**
- Реализован полный пользовательский поток от входа/регистрации командира до выбора орбиты и управления слотами.
- На `AuthScreen` поддерживается создание нескольких локальных профилей с выбором 1 из 6 эмблем-аватаров и быстрый выбор уже созданного командира в один тап.
- `HomeScreen` реактивно подписывается на `Flow` активного командира и его слотов из Room, автоматически отображая карточку «Продолжить экспедицию» для последнего активного слота и звание командира.
- `ScenarioSelectScreen` отображает все 4 орбитальных сценария, позволяет задать собственное название станции и выбрать целевой слот `1..3` (с предупреждением при перезаписи).
- `SaveSlotsScreen` управляет 3 слотами сохранений (прогресс солов, статус, дата последнего сохранения, загрузка и удаление с подтверждением).
- Вынесен отдельный полноценный экран **`AboutScreen` («О приложении»)** в полном соответствии с п. 2.2 ТЗ: эмблема `Bovor Studio`, авторы **Джундубаев Амир** и **Таубаев Бекзат**, `applicationId`, версия и стек технологий.

**Добавленные файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/auth/AuthScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/home/HomeScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/scenarios/ScenarioSelectScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/slots/SaveSlotsScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/settings/SettingsScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/about/AboutScreen.kt`

---

### Шаг 9 (Срез 2). Интеграция GameScreen с Room автосохранением и полная навигация

**Архитектурные решения:**
- `GameViewModel` переведён на фабрику `GameViewModel.Factory` с инъекцией `AuthRepository`, `GameRepository`, `SettingsRepository` и `SimulationEngine`.
- Каждое игровое действие (постройка, апгрейд, питание, ремонт, демонтаж, перезапуск) и каждый новый сол автоматически сохраняются в выбранный слот (`1..3`) в **Room SQLite**.
- При достижении победы или поражения автоматически вычисляется итоговый рейтинг (`ScoreCalculator`), обновляется статистика и звание командира, а запись заносится в таблицу `high_scores`.
- `StationMapCanvas` адаптирует цвет атмосферного горизонта под активный сценарий (голубая Земля, оранжевый Марс, ледяная Европа, фиолетовый Пояс астероидов).
- `AetherNavHost` объединил все 8 экранов Среза 2 (`Splash` → `Auth` / `Home` → `Scenarios` / `Slots` / `Settings` / `About` / `Game/{slotNumber}`).

- **Обновлённые и добавленные файлы:**
  - `gradle.properties` — добавлен флаг `android.disallowKotlinSourceSets=false` для совместимости KSP 2.2.10 с built-in Kotlin в AGP 9.4.1.
  - `app/src/main/java/com/bovorstudio/aetherstation/ui/components/{StationMapCanvas,ResourceHudBar}.kt`
  - `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/game/{GameViewModel,GameScreen}.kt`
  - `app/src/main/java/com/bovorstudio/aetherstation/ui/navigation/AetherNavHost.kt`, `MainActivity.kt`
  - `app/src/test/java/com/bovorstudio/aetherstation/domain/engine/Slice2Tests.kt` — тесты `PasswordHasher`, `ScoreCalculator`, модификаторов орбит и истории телеметрии.
- **Проверка сборки Среза 2:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` — **`BUILD SUCCESSFUL`** (46 задач, все 9 unit-тестов пройдены, собран `app-debug.apk`).

---

### Шаг 10 (Срез 3). Каталоги технологий (12), кризисных событий (20) и достижений (15)

**Архитектурные решения:**
- Сформированы чистые доменные каталоги без зависимостей от Android SDK:
  - `TechCatalog` — 12 технологий в 3 ветках (`Энергетика и защита`, `Биосфера и экипаж`, `Орбитальная инженерия`) с цепочками пререквизитов `Tier 1 → Tier 4` и функцией `computeModifiers(researchedIds): TechModifiers`.
  - `CrisisCatalog` — 20 уникальных сюжетных событий в 5 категориях (`УГРОЗА ОРБИТЫ`, `СБОЙ СИСТЕМ`, `ЭКИПАЖ`, `КОНТАКТ`, `АНОМАЛИЯ`), каждое с 2–3 тактическими решениями, проверкой достаточности ресурсов и гарантированным безопасным/резервным вариантом.
  - `AchievementCatalog` — 15 достижений с функцией автоматической проверки предикатов `evaluateUnlockedIds(state)`.

**Добавленные файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/domain/model/{Technology,CrisisEvent,Achievement}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/domain/engine/{TechCatalog,CrisisCatalog,AchievementCatalog}.kt`

---

### Шаг 11 (Срез 3). Интеграция технологий, кризисов и достижений в `SimulationEngine` и Room

**Архитектурные решения:**
- `SimulationEngine` полностью применяет `TechModifiers` во всех формулах: генерация солнечной энергии, скидка энергопотребления биосферы, урожайность и расход воды ферм, пассивная мораль, снижение потребления экипажа («Эдем»), скидки строительства/апгрейда/ремонта, бонус науки, усиление щитов и поглощение микрометеоритов.
- Добавлены операции `researchTechnology(state, techId)` и `resolveCrisis(state, choiceId)`. Каждые 3 сола (`sol >= 3`) автоматически активируется сюжетный кризис из `CrisisCatalog`, который приостанавливает симуляцию до принятия решения командиром.
- Активированы требования по технологиям (`targetTechs`) во всех 4 сценариях и добавлен бонус `+800` за «Гиперпространственный маяк» в `ScoreCalculator`.
- В `GameRepository` подключено сохранение и реактивное наблюдение разблокированных достижений через таблицу Room `unlocked_achievements` без изменения схемы БД. Версия сборки обновлена до `1.0.0`.

**Обновлённые файлы:**
- `app/build.gradle.kts`, `domain/model/{Scenario,StationState}.kt`
- `domain/engine/{SimulationEngine,ScoreCalculator}.kt`
- `domain/repository/GameRepository.kt`, `data/repository/GameRepositoryImpl.kt`

---

### Шаг 12 (Срез 3). UI Дерева технологий, Телеметрии (Canvas-графики), Кризисов и Зала славы

**Архитектурные решения:**
- В игровой экран встроена 4-вкладочная панель (**Карта** / **Технологии** / **Телеметрия** / **Бортжурнал**), позволяющая без выхода из сессии управлять орбитальной схемой, исследовать 12 технологий, анализировать графики телеметрии и читать полный журнал событий.
- `TelemetryLineChartCanvas` отрисовывает историю последних 30 солов на `Compose Canvas` с пунктирной сеткой, точками актуальных значений и переключением групп (*Биосфера*, *Ресурсы*, *Станция %*).
- При наступлении кризисного события (`station.activeCrisis != null`) авто-симуляция автоматически ставится на паузу и отображается диалог `CrisisEventDialog` с оценкой доступности вариантов по ресурсам.
- После каждого игрового шага `GameViewModel` проверяет предикаты `AchievementCatalog` и записывает новые ачивки в Room с выводом уведомления `🏆 Достижение открыто`.
- Добавлен экран **`AchievementsScreen`** (2 вкладки: *15 достижений* с прогресс-баром и *Зал славы* с фильтрацией рекордов по 4 орбитам), подключённый к `HomeScreen` и `AetherNavHost`.

**Добавленные и обновлённые файлы:**
- `app/src/main/java/com/bovorstudio/aetherstation/ui/components/{TechTreePanel,TelemetryAnalyticsPanel}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/game/{GameViewModel,GameScreen}.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/achievements/AchievementsScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/screens/home/HomeScreen.kt`
- `app/src/main/java/com/bovorstudio/aetherstation/ui/navigation/AetherNavHost.kt`

---

### Шаг 13 (Срез 3). Тестирование полной игровой логики и сборка Release APK v1.0.0

**Результаты верификации:**
- Добавлены юнит-тесты `Slice3Tests` (проверка полноты всех каталогов 12/20/15/4, пререквизитов и модификаторов технологий, жизненного цикла кризисных событий, предикатов достижений и бонуса «Гиперпространственного маяка»); обновлены тесты победы в `SimulationEngineTest` с учётом исследования технологий и разрешения кризисов.
- Прогнана полная сборка `.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon`:
  - **`BUILD SUCCESSFUL`** (97 задач, `lintVitalRelease` без ошибок).
  - Все **13 unit-тестов** пройдены (`SimulationEngineTest` + `Slice2Tests` + `Slice3Tests`).
  - Собран готовый установочный Release APK: `app/build/outputs/apk/release/app-release.apk` (`v1.0.0`, `com.bovorstudio.aetherstation`).

**Добавленные файлы:**
- `app/src/test/java/com/bovorstudio/aetherstation/domain/engine/Slice3Tests.kt`

---

### Шаг 14 (Срез 4 — Финал). Живая проверка на эмуляторе, медиаматериалы и комплект сдачи ТЗ

**Выполнено и проверено:**
- **Эмулятор Android API 37 (`Medium_Phone_API_37.0`, `1080×2400`):** установлен и пройден живой сценарий на Release APK (`com.bovorstudio.aetherstation`, v1.0.0) — **0 крашей в `logcat`**.
- **Скриншоты и видео UX:** сняты **12 реальных скриншотов** всех ключевых экранов (`docs/screenshots/01_splash.png` .. `12_save_slots.png`) и записана видеодемонстрация пользовательского опыта `deliverables/AetherStation_UX_Demo.mp4` (`720×1600`, 12.8 МБ).
- **Репозиторий и Releases:** оформлен корневой `README.md` со всеми 12 скриншотами, подготовлена инструкция публикации для дуо (2 контрибьютора + загрузка `deliverables/AetherStation-v1.0.0.apk` в GitHub Releases) в `docs/GITHUB_RELEASE_GUIDE.md`.
- **Отчётная документация:**
  - `deliverables/Отчет_AetherStation_SatbayevUniversity.docx` — отчёт по стандартам Satbayev University (Times New Roman 14 пт, интервал 1.5, поля 30/15/20/20 мм, 6 таблиц, 6 парных рисунков с реальными скриншотами, сведения об исполнителях, контрольный перечень 13/13).
  - `deliverables/Презентация_AetherStation.pptx` — 11-слайдовая презентация с оригинальным дизайном *Orbital Tactical HUD* и встроенным видео `AetherStation_UX_Demo.mp4` на слайде 9.
