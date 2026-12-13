package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.MoonBoardData
import com.example.model.PlayerSetupConfig
import com.example.ui.screens.GameBoardScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.MoonOPolyTheme
import com.example.viewmodel.MoonGameViewModel
import kotlinx.serialization.Serializable

@Serializable
object LobbyRoute

@Serializable
object GameRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoonOPolyTheme {
                val navController = rememberNavController()
                val viewModel: MoonGameViewModel = viewModel()
                val gameState by viewModel.uiState.collectAsStateWithLifecycle()
                val storedSettings by viewModel.storedSettings.collectAsStateWithLifecycle()

                var lastConfigs by remember { mutableStateOf(MoonBoardData.defaultSetupConfigs().take(3)) }
                var lastStartingCredits by remember { mutableStateOf(1500) }
                var lastOasisEnabled by remember { mutableStateOf(true) }

                NavHost(
                    navController = navController,
                    startDestination = LobbyRoute
                ) {
                    composable<LobbyRoute> {
                        LobbyScreen(
                            storedSettings = storedSettings,
                            onStartGame = { configs, credits, oasisEnabled ->
                                lastConfigs = configs
                                lastStartingCredits = credits
                                lastOasisEnabled = oasisEnabled
                                viewModel.startNewGame(configs, credits, oasisEnabled)
                                navController.navigate(GameRoute) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable<GameRoute> {
                        GameBoardScreen(
                            state = gameState,
                            viewModel = viewModel,
                            onExitToLobby = {
                                viewModel.exitToLobby()
                                navController.popBackStack(LobbyRoute, inclusive = false)
                            },
                            onPlayAgain = {
                                viewModel.startNewGame(lastConfigs, lastStartingCredits, lastOasisEnabled)
                            }
                        )
                    }
                }
            }
        }
    }
}
