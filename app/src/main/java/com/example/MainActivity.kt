package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ArenaCanvas
import com.example.game.MatchPhase
import com.example.game.PlayerId
import com.example.game.StickBrawlViewModel
import com.example.ui.DualTouchControlsOverlay
import com.example.ui.GameHud
import com.example.ui.HowToPlayScreen
import com.example.ui.PauseOverlay
import com.example.ui.StartScreenOverlay
import com.example.ui.WinnerOverlay
import com.example.ui.theme.StickBrawlTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            StickBrawlTheme {
                StickBrawlApp()
            }
        }
    }
}

@Composable
fun StickBrawlApp(
    viewModel: StickBrawlViewModel = viewModel()
) {
    val gameState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val isDown = when (event.type) {
                    KeyEventType.KeyDown -> true
                    KeyEventType.KeyUp -> false
                    else -> return@onPreviewKeyEvent false
                }
                when (event.key) {
                    // Player 1: W/A/S/D + F punch + E/S kick + G block
                    Key.A -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(left = isDown) }; true }
                    Key.D -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(right = isDown) }; true }
                    Key.W -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(jump = isDown) }; true }
                    Key.F -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(punch = isDown) }; true }
                    Key.E, Key.S -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(kick = isDown) }; true }
                    Key.G -> { viewModel.updateKeyInput(PlayerId.P1) { it.copy(block = isDown) }; true }

                    // Player 2: Arrow keys + K punch + J/Down kick + L block
                    Key.DirectionLeft -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(left = isDown) }; true }
                    Key.DirectionRight -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(right = isDown) }; true }
                    Key.DirectionUp -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(jump = isDown) }; true }
                    Key.K -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(punch = isDown) }; true }
                    Key.J, Key.DirectionDown -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(kick = isDown) }; true }
                    Key.L -> { viewModel.updateKeyInput(PlayerId.P2) { it.copy(block = isDown) }; true }

                    Key.Escape -> {
                        if (isDown) viewModel.togglePause()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // 60fps Canvas Arena is always rendered as the live stage
        ArenaCanvas(gameState = gameState)

        when (gameState.phase) {
            MatchPhase.START -> {
                StartScreenOverlay(
                    isSoundEnabled = gameState.isSoundEnabled,
                    onStartTwoPlayer = viewModel::startTwoPlayerMatch,
                    onHowToPlay = viewModel::openHowToPlay,
                    onToggleSound = viewModel::toggleSound
                )
            }

            MatchPhase.HOW_TO_PLAY -> {
                HowToPlayScreen(onBack = viewModel::backToStart)
            }

            MatchPhase.ROUND_INTRO,
            MatchPhase.FIGHTING,
            MatchPhase.ROUND_OVER -> {
                GameHud(
                    gameState = gameState,
                    onToggleSound = viewModel::toggleSound,
                    onTogglePause = viewModel::togglePause
                )

                if (gameState.phase == MatchPhase.FIGHTING && !gameState.isPaused) {
                    DualTouchControlsOverlay(
                        onP1Input = { viewModel.updateTouchInput(PlayerId.P1, it) },
                        onP2Input = { viewModel.updateTouchInput(PlayerId.P2, it) }
                    )
                }

                if (gameState.isPaused) {
                    PauseOverlay(
                        isSoundEnabled = gameState.isSoundEnabled,
                        onResume = viewModel::resumeGame,
                        onRestart = viewModel::startTwoPlayerMatch,
                        onToggleSound = viewModel::toggleSound,
                        onMainMenu = viewModel::backToStart
                    )
                }
            }

            MatchPhase.MATCH_OVER -> {
                GameHud(
                    gameState = gameState,
                    onToggleSound = viewModel::toggleSound,
                    onTogglePause = viewModel::togglePause
                )
                WinnerOverlay(
                    gameState = gameState,
                    onRematch = viewModel::startTwoPlayerMatch,
                    onMainMenu = viewModel::backToStart
                )
            }
        }
    }
}
