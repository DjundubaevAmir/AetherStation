package com.bovorstudio.aetherstation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bovorstudio.aetherstation.di.AppContainer
import com.bovorstudio.aetherstation.ui.screens.about.AboutScreen
import com.bovorstudio.aetherstation.ui.screens.achievements.AchievementsScreen
import com.bovorstudio.aetherstation.ui.screens.auth.AuthScreen
import com.bovorstudio.aetherstation.ui.screens.game.GameScreen
import com.bovorstudio.aetherstation.ui.screens.game.GameViewModel
import com.bovorstudio.aetherstation.ui.screens.home.HomeScreen
import com.bovorstudio.aetherstation.ui.screens.scenarios.ScenarioSelectScreen
import com.bovorstudio.aetherstation.ui.screens.settings.SettingsScreen
import com.bovorstudio.aetherstation.ui.screens.slots.SaveSlotsScreen
import com.bovorstudio.aetherstation.ui.screens.splash.SplashScreen
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val HOME = "home"
    const val SCENARIOS = "scenarios?slot={slot}"
    const val SLOTS = "slots"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val GAME = "game/{slotNumber}"

    fun scenarios(preselectedSlot: Int? = null): String =
        if (preselectedSlot != null) "scenarios?slot=$preselectedSlot" else "scenarios?slot=-1"

    fun game(slotNumber: Int): String = "game/$slotNumber"
}

@Composable
fun AetherNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    scope.launch {
                        val activeId = container.authRepository.getActiveCommanderId()
                        val target = if (activeId != null) Routes.HOME else Routes.AUTH
                        navController.navigate(target) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.AUTH) {
            AuthScreen(
                authRepository = container.authRepository,
                onAuthenticated = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                authRepository = container.authRepository,
                gameRepository = container.gameRepository,
                onContinueSlot = { slot -> navController.navigate(Routes.game(slot)) },
                onNewExpedition = { navController.navigate(Routes.scenarios()) },
                onOpenSaveSlots = { navController.navigate(Routes.SLOTS) },
                onOpenAchievements = { navController.navigate(Routes.ACHIEVEMENTS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                onLoggedOut = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.SCENARIOS,
            arguments = listOf(navArgument("slot") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val rawSlot = entry.arguments?.getInt("slot") ?: -1
            ScenarioSelectScreen(
                preselectedSlot = rawSlot.takeIf { it in 1..3 },
                authRepository = container.authRepository,
                gameRepository = container.gameRepository,
                simulationEngine = container.simulationEngine,
                onBack = { navController.popBackStack() },
                onLaunchSlot = { slot ->
                    navController.navigate(Routes.game(slot)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }

        composable(Routes.SLOTS) {
            SaveSlotsScreen(
                authRepository = container.authRepository,
                gameRepository = container.gameRepository,
                onBack = { navController.popBackStack() },
                onLoadSlot = { slot -> navController.navigate(Routes.game(slot)) },
                onCreateInSlot = { slot -> navController.navigate(Routes.scenarios(slot)) }
            )
        }

        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(
                authRepository = container.authRepository,
                gameRepository = container.gameRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settingsRepository = container.settingsRepository,
                authRepository = container.authRepository,
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("slotNumber") { type = NavType.IntType })
        ) { entry ->
            val slotNumber = entry.arguments?.getInt("slotNumber") ?: 1
            val vm: GameViewModel = viewModel(
                key = "game_slot_$slotNumber",
                factory = GameViewModel.Factory(
                    slotNumber = slotNumber,
                    authRepository = container.authRepository,
                    gameRepository = container.gameRepository,
                    settingsRepository = container.settingsRepository,
                    engine = container.simulationEngine
                )
            )
            GameScreen(
                viewModel = vm,
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onOpenAbout = { navController.navigate(Routes.ABOUT) }
            )
        }
    }
}
