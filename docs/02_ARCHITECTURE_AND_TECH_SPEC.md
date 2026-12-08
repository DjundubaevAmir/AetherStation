# AetherStation — Техническая архитектура и спецификация

## 1. Технологический стек (Android Studio)

Проект проектируется как современный нативный Android-проект на **Kotlin** с декларативным UI на **Jetpack Compose** и сборкой через **Gradle Kotlin DSL (`.kts`)**, полностью совместимый с установленной версией Android Studio и Android SDK.

| Категория | Технология / Библиотека | Назначение |
|---|---|---|
| Язык | **Kotlin 2.x** | Основной язык разработки, корутины, sealed-классы, data-классы |
| UI-фреймворк | **Jetpack Compose + Material 3** | Адаптивный интерфейс в стиле Sci-Fi HUD, плавные анимации |
| Кастомная графика | **Compose Canvas API** | Интерактивная 2D-карта орбитальной станции, энерголинии, звёздное поле, графики телеметрии |
| Архитектура | **Clean Architecture + MVVM + UDF** | Разделение ответственности (`domain` / `data` / `ui`), однонаправленный поток `StateFlow` |
| Локальная БД | **Room (SQLite) + KSP** | Профили командиров, 3 слота сохранений, модули, технологии, бортжурнал, достижения, таблица рекордов |
| Настройки | **Jetpack DataStore (Preferences)** | Активная сессия, настройки звука/вибрации, скорость симуляции, обучающие подсказки |
| Навигация | **Jetpack Navigation Compose** | Типобезопасная маршрутизация между 12 экранами приложения |
| Асинхронность | **Kotlin Coroutines & Flow** | Игровой цикл симуляции (таймер солов), реактивные запросы к БД |
| Заставка | **AndroidX Core SplashScreen + Compose Splash** | Мгновенный старт системы + анимированный логотип студии `Bovor Studio` |
| Сериализация | **Kotlinx Serialization (JSON)** | Сохранение снимков истории телеметрии и экспорт/бэкап параметров слота |
| Звук и тактильность | **Android ToneGenerator / SoundPool + HapticFeedback** | Космические тактильные отклики при постройке, нажатии и тревогах |
| Тестирование | **JUnit 4 / Kotlin Test** | Юнит-тесты игрового движка `SimulationEngine` (баланс, условия победы/поражения, кризисы) |

---

## 2. Архитектура приложения (Clean Architecture + MVVM)

```mermaid
flowchart TB
    subgraph UI["UI Layer (Jetpack Compose + ViewModels)"]
        Screens["12 Screens + StationCanvas + TelemetryCharts"]
        VM["ViewModels (StateFlow<UiState> / SharedFlow<UiEffect>)"]
        Screens <--> VM
    end

    subgraph Domain["Domain Layer (Pure Kotlin)"]
        Models["Game Models (StationState, Module, Tech, Event, Scenario)"]
        Engine["SimulationEngine (расчёт сола, кризисы, победа/поражение)"]
        UseCases["UseCases (BuildModule, Upgrade, AdvanceSol, ResolveEvent, Auth)"]
        RepoIf["Repository Interfaces"]
        UseCases --> Engine
        UseCases --> RepoIf
    end

    subgraph Data["Data Layer (Room + DataStore)"]
        RepoImpl["Repository Implementations"]
        RoomDB["AetherDatabase (Room SQLite + DAOs)"]
        DataStore["UserPreferencesDataStore"]
        RepoImpl --> RoomDB
        RepoImpl --> DataStore
    end

    VM --> UseCases
    Data -.implements.-> RepoIf
```

### Структура пакетов проекта (`com.bovorstudio.aetherstation`)

```text
app/src/main/java/com/nebulaforge/aetherstation/
├── AetherApplication.kt            # Инициализация AppContainer (чистый DI без лишней магии)
├── MainActivity.kt                 # Точка входа, Edge-to-Edge, SplashScreen API
├── di/
│   └── AppContainer.kt             # Контейнер зависимостей (БД, репозитории, движок, фабрики VM)
├── domain/
│   ├── model/
│   │   ├── ResourceBundle.kt       # Энергия, O2, H2O, Еда, Мораль, Сплав, Наука, Корпус
│   │   ├── ModuleType.kt           # 10 типов модулей, уровни 1..3, формулы стоимости/выработки
│   │   ├── StationModule.kt        # Экземпляр модуля в слоте (slotIndex, level, hp, isPowered)
│   │   ├── Technology.kt           # 12 технологий (3 ветки, пререквизиты, эффекты)
│   │   ├── Scenario.kt             # 4 орбитальных сценария и их модификаторы/цели
│   │   ├── CrisisEvent.kt          # 20 сюжетных событий и варианты решений
│   │   ├── StationState.kt         # Полный снимок состояния текущей игры
│   │   ├── TelemetryPoint.kt       # Точка истории ресурсов для графиков
│   │   ├── Achievement.kt          # 15 достижений и условия их разблокировки
│   │   └── CommanderProfile.kt     # Аккаунт игрока, звание, аватар, статистика
│   ├── engine/
│   │   ├── SimulationEngine.kt     # Детерминированный расчёт нового сола и баланса
│   │   ├── CrisisCatalog.kt        # Каталог из 20 событий с весами и условиями появления
│   │   ├── TechCatalog.kt          # Граф 12 технологий и агрегация бонусов
│   │   ├── ScenarioCatalog.kt      # Описание 4 орбит и проверка условий победы
│   │   └── ScoreCalculator.kt      # Формула итогового рейтинга и расчёт звания
│   └── repository/
│       ├── AuthRepository.kt
│       ├── GameRepository.kt
│       └── SettingsRepository.kt
├── data/
│   ├── local/
│   │   ├── AetherDatabase.kt       # RoomDatabase (version = 1)
│   │   ├── entity/                 # 7 таблиц SQLite
│   │   ├── dao/                    # CommanderDao, SaveSlotDao, HighScoreDao, AchievementDao
│   │   └── PreferencesManager.kt   # Jetpack DataStore
│   ├── mapper/
│   │   └── GameMappers.kt          # Преобразование Entity <-> Domain
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── GameRepositoryImpl.kt
│       └── SettingsRepositoryImpl.kt
└── ui/
    ├── theme/                      # Color.kt, Type.kt, Theme.kt (Orbital Sci-Fi Design System)
    ├── navigation/                 # Screen.kt, AetherNavHost.kt
    ├── components/                 # ResourceHudBar, StationMapCanvas, TelemetryChartCanvas, SciFiCard
    └── screens/
        ├── splash/                 # Анимированная заставка студии Bovor Studio
        ├── auth/                   # Вход / регистрация профиля командира
        ├── home/                   # Главный центр управления (меню)
        ├── scenarios/              # Выбор планеты / орбиты
        ├── slots/                  # Управление 3 слотами сохранений
        ├── game/                   # Главный игровой экран (карта, строительство, события, бортжурнал)
        ├── tech/                   # Интерактивное дерево технологий
        ├── analytics/              # Графики телеметрии и состояние экипажа
        ├── achievements/           # Достижения и Зал славы (рекорды)
        ├── summary/                # Итоги экспедиции (Победа / Крушение)
        ├── settings/               # Настройки приложения
        └── about/                  # Обязательный экран «О приложении» (п. 2.2 ТЗ)
```

---

## 3. Схема базы данных Room (SQLite)

```mermaid
erDiagram
    COMMANDER_PROFILES ||--o{ SAVE_SLOTS : owns
    COMMANDER_PROFILES ||--o{ UNLOCKED_ACHIEVEMENTS : earns
    COMMANDER_PROFILES ||--o{ HIGH_SCORES : achieves
    SAVE_SLOTS ||--o{ STATION_MODULES : contains
    SAVE_SLOTS ||--o{ RESEARCHED_TECHS : unlocks
    SAVE_SLOTS ||--o{ MISSION_LOGS : records

    COMMANDER_PROFILES {
        long id PK
        string callsign UK
        string passwordHash
        int avatarId
        int totalMissions
        int totalVictories
        int bestScore
        long createdAt
    }

    SAVE_SLOTS {
        long id PK
        long commanderId FK
        int slotNumber
        string stationName
        string scenarioId
        int currentSol
        int crewCount
        int crewCapacity
        float energyNet
        float energyStorage
        float oxygen
        float water
        float food
        float morale
        float alloy
        float science
        float hullIntegrity
        int zeroOxygenStreak
        int zeroMoraleStreak
        string telemetryJson
        string status
        long updatedAt
    }

    STATION_MODULES {
        long id PK
        long saveSlotId FK
        int slotIndex
        string moduleType
        int level
        float healthPercent
        boolean isPowered
    }

    RESEARCHED_TECHS {
        long id PK
        long saveSlotId FK
        string techId
        int unlockedAtSol
    }

    MISSION_LOGS {
        long id PK
        long saveSlotId FK
        int sol
        string severity
        string title
        string description
        long timestamp
    }

    UNLOCKED_ACHIEVEMENTS {
        long id PK
        long commanderId FK
        string achievementId
        long unlockedAt
    }

    HIGH_SCORES {
        long id PK
        long commanderId FK
        string commanderCallsign
        string scenarioId
        string stationName
        int solsSurvived
        int finalCrew
        int techsUnlocked
        int score
        boolean isVictory
        long achievedAt
    }
```

### Обеспечение безопасности и целостности данных
- Пароли аккаунтов командиров никогда не хранятся в открытом виде — используется криптографическое хеширование **SHA-256 с солью**.
- Все операции сохранения сола выполняются в единой **Room-транзакции (`@Transaction`)**, что исключает повреждение сохранения при сворачивании или закрытии приложения.
- При удалении слота каскадно (`ForeignKey.CASCADE`) очищаются модули, технологии и бортжурнал данного слота.

---

## 4. Карта экранов и навигация (12 экранов)

```mermaid
flowchart TD
    Splash["1. Splash Screen\n(логотип Bovor Studio)"] --> Auth["2. Профиль / Авторизация\n(Вход / Регистрация командира)"]
    Auth --> Home["3. Главный центр управления\n(Главное меню)"]
    Home --> Scenarios["4. Выбор сценария\n(4 орбиты + название станции)"]
    Home --> Slots["5. Слоты сохранений\n(3 слота: загрузить / удалить)"]
    Home --> Achievements["6. Достижения и Рекорды\n(15 ачивок + Зал славы)"]
    Home --> Settings["7. Настройки\n(скорость, звук, подсказки, выход)"]
    Home --> About["8. О приложении\n(Авторы, студия, версия, стек)"]
    Scenarios --> Game["9. Игровой экран станции\n(Canvas-карта + HUD + Строительство + Кризисы)"]
    Slots --> Game
    Home -- "Продолжить" --> Game
    Game --> Tech["10. Дерево технологий\n(3 ветки × 4 узла)"]
    Game --> Analytics["11. Телеметрия и Экипаж\n(Графики Canvas + сводка)"]
    Game --> Summary["12. Итоги экспедиции\n(Победа / Крушение / Счёт)"]
    Summary --> Home
```

---

## 5. Игровой движок (`SimulationEngine`)

Движок полностью отделён от Android SDK (находится в `domain/engine`), что позволяет покрыть его быстрыми **JUnit-тестами**.

### Алгоритм расчёта одного сола (`advanceSol(state: StationState)`)
1. **Сбор технологических модификаторов:** вычисление бонусов солнечной энергии, скидок потребления, усиления щитов и экосистемы.
2. **Расчёт энергобаланса:**
   - Суммируется генерация активных энергетических модулей (с учётом коэффициента солнечности орбиты и модификаторов бурь).
   - Суммируется потребление всех включённых модулей.
   - Если `netEnergy < 0`, дефицит покрывается из накопителя батарей; при истощении батарей отключаются второстепенные модули (Лаборатория → Дрон-док → Щиты), мораль `-6%`.
3. **Расчёт производства и потребления ресурсов:**
   - Применяется множитель эффективности от морали: `≥80% → ×1.15`, `30..79% → ×1.0`, `<30% → ×0.75`.
   - Применяется износ/повреждение модуля (модуль с `50% HP` работает на `50%` мощности).
   - Вычитается потребление экипажа (`O₂`, `H₂O`, `Еда`) с учётом технологии «Эдем».
4. **Приток экипажа и состояние систем:**
   - Каждые 4 сола при `crew < capacity` и `morale ≥ 50%` прибывают `+2` колониста.
   - Обновление счётчиков критических серий (`zeroOxygenStreak`, `zeroMoraleStreak`).
   - Медленное восстановление корпуса при активном Щитовом генераторе.
5. **Запись точки телеметрии** (последние 30 солов) для графиков на экране «Аналитика».
6. **Проверка кризисного события:** генерация подходящего события из `CrisisCatalog` с учётом текущего сола и орбиты (паузит авто-симуляцию до выбора игрока).
7. **Проверка условий победы / поражения** и проверка новых достижений.

---

## 6. Визуальная дизайн-система (Orbital Tactical HUD)

- **Основной фон:** глубокий космос `#070B14`, карточки с лёгким контрастом `#101829` и тонкой неоновой обводкой `#1E3252`.
- **Акцентные цвета телеметрии:**
  - `Cyan (#22D3EE)` — основная интерактивность, энергия, наука, связи на карте;
  - `Emerald (#10B981)` — стабильный рост, биосфера, победа;
  - `Amber (#F59E0B)` — предупреждения, титан/строительство, средний риск;
  - `Crimson (#EF4444)` — критическая тревога, пробой корпуса, нехватка O₂;
  - `Violet (#A78BFA)` — технологии, медотсек, особые события.
- **Типографика:** чёткая иерархия Material 3 с моноширинными цифрами (`FontFeature("tnum")`) для показателей ресурсов и счётчика солов, чтобы цифры не «прыгали» при обновлении.
- **Адаптивная иконка:** векторная эмблема орбитального кольца станции в цианово-индиговой палитре — одинаково чисто выглядит в круглой, квадратной и squircle-масках на любом Android-лаунчере.
