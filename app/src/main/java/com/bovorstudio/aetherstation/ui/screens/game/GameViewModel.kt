package com.bovorstudio.aetherstation.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bovorstudio.aetherstation.domain.engine.AchievementCatalog
import com.bovorstudio.aetherstation.domain.engine.ActionResult
import com.bovorstudio.aetherstation.domain.engine.ScoreCalculator
import com.bovorstudio.aetherstation.domain.engine.SimulationEngine
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.model.StationModule
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.domain.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SimulationSpeed(val label: String, val tickDelayMs: Long?) {
    PAUSED("Пауза", null),
    NORMAL_1X("1×", 4500L),
    FAST_2X("2×", 2200L)
}

enum class GameTab(val label: String) {
    MAP("Карта"),
    TECH("Технологии"),
    TELEMETRY("Телеметрия"),
    LOG("Журнал")
}

data class GameUiState(
    val slotNumber: Int = 1,
    val station: StationState,
    val speed: SimulationSpeed = SimulationSpeed.PAUSED,
    val selectedTab: GameTab = GameTab.MAP,
    val selectedSlotIndex: Int? = null,
    val feedbackMessage: String? = null,
    val hintsEnabled: Boolean = true,
    val isLoading: Boolean = true,
    val finalScore: Int? = null
)

class GameViewModel(
    private val slotNumber: Int,
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository,
    private val settingsRepository: SettingsRepository,
    private val engine: SimulationEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(
            slotNumber = slotNumber,
            station = engine.createInitialState(ScenarioCatalog.EARTH_HORIZON),
            isLoading = true
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null
    private var commanderId: Long? = null
    private var commanderCallsign: String = "Commander"
    private var outcomeRecorded: Boolean = false

    init {
        viewModelScope.launch {
            val activeCommander = authRepository.observeActiveCommander().first()
            commanderId = activeCommander?.id ?: authRepository.getActiveCommanderId()
            commanderCallsign = activeCommander?.callsign ?: "Commander"

            val settings = settingsRepository.observeSettings().first()
            val defaultSpeed = runCatching { SimulationSpeed.valueOf(settings.defaultSpeedName) }
                .getOrDefault(SimulationSpeed.PAUSED)

            val loaded = commanderId?.let { gameRepository.loadSlot(it, slotNumber) }
            val state = loaded ?: engine.createInitialState(ScenarioCatalog.EARTH_HORIZON).also { fresh ->
                commanderId?.let { id -> gameRepository.saveSlot(id, slotNumber, fresh) }
            }
            outcomeRecorded = state.status != GameStatus.ACTIVE

            val startSpeed = if (state.status == GameStatus.ACTIVE && state.activeCrisis == null) {
                defaultSpeed
            } else {
                SimulationSpeed.PAUSED
            }
            _uiState.update {
                it.copy(
                    station = state,
                    speed = startSpeed,
                    hintsEnabled = settings.hintsEnabled,
                    isLoading = false,
                    finalScore = if (state.status != GameStatus.ACTIVE) ScoreCalculator.calculate(state) else null
                )
            }
            restartAutoLoop(startSpeed)
        }
    }

    fun effectiveBuildCost(type: ModuleType): Int = engine.effectiveBuildCost(_uiState.value.station, type)
    fun effectiveUpgradeCost(module: StationModule): Int = engine.effectiveUpgradeCost(_uiState.value.station, module)
    fun effectiveRepairCost(module: StationModule): Int = engine.effectiveRepairCost(_uiState.value.station, module)

    fun onSelectTab(tab: GameTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onSlotTapped(slotIndex: Int) {
        val station = _uiState.value.station
        if (station.moduleAt(slotIndex) == null && !station.isSlotUnlocked(slotIndex)) {
            _uiState.update {
                it.copy(feedbackMessage = "Слот #$slotIndex заблокирован: сначала постройте смежный отсек во внутреннем кольце.")
            }
            return
        }
        _uiState.update { it.copy(selectedSlotIndex = slotIndex) }
    }

    fun onDismissSlotSheet() {
        _uiState.update { it.copy(selectedSlotIndex = null) }
    }

    fun onBuildModule(slotIndex: Int, type: ModuleType) {
        applyAction(engine.buildModule(_uiState.value.station, slotIndex, type), closeSheet = true)
    }

    fun onUpgradeModule(slotIndex: Int) {
        applyAction(engine.upgradeModule(_uiState.value.station, slotIndex), closeSheet = false)
    }

    fun onTogglePower(slotIndex: Int) {
        applyAction(engine.toggleModulePower(_uiState.value.station, slotIndex), closeSheet = false)
    }

    fun onRepairModule(slotIndex: Int) {
        applyAction(engine.repairModule(_uiState.value.station, slotIndex), closeSheet = false)
    }

    fun onDemolishModule(slotIndex: Int) {
        applyAction(engine.demolishModule(_uiState.value.station, slotIndex), closeSheet = true)
    }

    fun onResearchTechnology(techId: String) {
        applyAction(engine.researchTechnology(_uiState.value.station, techId), closeSheet = false)
    }

    fun onResolveCrisis(choiceId: String) {
        val prev = _uiState.value.station
        when (val result = engine.resolveCrisis(prev, choiceId)) {
            is ActionResult.Success -> {
                val next = result.state
                val finishedNow = prev.status == GameStatus.ACTIVE && next.status != GameStatus.ACTIVE
                val score = if (next.status != GameStatus.ACTIVE) ScoreCalculator.calculate(next) else null
                _uiState.update {
                    it.copy(
                        station = next,
                        finalScore = score
                    )
                }
                persistState(next)
                checkAndUnlockAchievements(next)
                if (finishedNow && score != null) {
                    recordOutcomeOnce(next, score)
                }
            }
            is ActionResult.Failure -> {
                _uiState.update { it.copy(feedbackMessage = result.reason) }
            }
        }
    }

    fun onStepNextSol() {
        if (_uiState.value.station.activeCrisis != null) return
        advanceSingleSol()
    }

    fun onSetSpeed(speed: SimulationSpeed) {
        val st = _uiState.value.station
        if ((st.status != GameStatus.ACTIVE || st.activeCrisis != null) && speed != SimulationSpeed.PAUSED) {
            return
        }
        _uiState.update { it.copy(speed = speed) }
        restartAutoLoop(speed)
    }

    fun onRestartScenario() {
        simulationJob?.cancel()
        outcomeRecorded = false
        val current = _uiState.value.station
        val fresh = engine.createInitialState(
            scenario = current.scenario,
            stationName = current.stationName
        )
        _uiState.update {
            it.copy(
                station = fresh,
                speed = SimulationSpeed.PAUSED,
                selectedTab = GameTab.MAP,
                selectedSlotIndex = null,
                finalScore = null
            )
        }
        persistState(fresh)
    }

    fun onClearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun applyAction(result: ActionResult, closeSheet: Boolean) {
        when (result) {
            is ActionResult.Success -> {
                _uiState.update {
                    it.copy(
                        station = result.state,
                        selectedSlotIndex = if (closeSheet) null else it.selectedSlotIndex
                    )
                }
                persistState(result.state)
                checkAndUnlockAchievements(result.state)
            }
            is ActionResult.Failure -> {
                _uiState.update { it.copy(feedbackMessage = result.reason) }
            }
        }
    }

    private fun advanceSingleSol() {
        val prev = _uiState.value.station
        val next = engine.advanceSol(prev)
        val finishedNow = prev.status == GameStatus.ACTIVE && next.status != GameStatus.ACTIVE
        val score = if (next.status != GameStatus.ACTIVE) ScoreCalculator.calculate(next) else null
        val shouldPause = next.status != GameStatus.ACTIVE || next.activeCrisis != null

        if (shouldPause) {
            simulationJob?.cancel()
        }

        _uiState.update {
            it.copy(
                station = next,
                speed = if (shouldPause) SimulationSpeed.PAUSED else it.speed,
                finalScore = score
            )
        }
        persistState(next)
        checkAndUnlockAchievements(next)

        if (finishedNow && score != null) {
            recordOutcomeOnce(next, score)
        }
    }

    private fun recordOutcomeOnce(state: StationState, score: Int) {
        if (outcomeRecorded) return
        outcomeRecorded = true
        val cmdId = commanderId ?: return
        viewModelScope.launch {
            gameRepository.recordExpeditionOutcome(cmdId, commanderCallsign, state, score)
        }
    }

    private fun checkAndUnlockAchievements(state: StationState) {
        val cmdId = commanderId ?: return
        val candidates = AchievementCatalog.evaluateUnlockedIds(state)
        if (candidates.isEmpty()) return
        viewModelScope.launch {
            val newlyUnlocked = gameRepository.unlockAchievements(cmdId, candidates)
            if (newlyUnlocked.isNotEmpty()) {
                val firstTitle = AchievementCatalog.byId(newlyUnlocked.first())?.title ?: return@launch
                val suffix = if (newlyUnlocked.size > 1) " (+${newlyUnlocked.size - 1})" else ""
                _uiState.update {
                    it.copy(feedbackMessage = "🏆 Достижение открыто: «$firstTitle»$suffix")
                }
            }
        }
    }

    private fun persistState(state: StationState) {
        val cmdId = commanderId ?: return
        viewModelScope.launch {
            gameRepository.saveSlot(cmdId, slotNumber, state)
        }
    }

    private fun restartAutoLoop(speed: SimulationSpeed) {
        simulationJob?.cancel()
        val delayMs = speed.tickDelayMs ?: return
        simulationJob = viewModelScope.launch {
            while (isActive) {
                delay(delayMs)
                val current = _uiState.value.station
                if (current.status != GameStatus.ACTIVE || current.activeCrisis != null) {
                    _uiState.update { it.copy(speed = SimulationSpeed.PAUSED) }
                    break
                }
                advanceSingleSol()
            }
        }
    }

    override fun onCleared() {
        simulationJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val slotNumber: Int,
        private val authRepository: AuthRepository,
        private val gameRepository: GameRepository,
        private val settingsRepository: SettingsRepository,
        private val engine: SimulationEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(
                slotNumber = slotNumber,
                authRepository = authRepository,
                gameRepository = gameRepository,
                settingsRepository = settingsRepository,
                engine = engine
            ) as T
        }
    }
}
