package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StickBrawlViewModel : ViewModel() {

    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameState())
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    @Volatile
    private var p1TouchInput = FighterInput()

    @Volatile
    private var p2TouchInput = FighterInput()

    @Volatile
    private var p1KeyInput = FighterInput()

    @Volatile
    private var p2KeyInput = FighterInput()

    init {
        startGameLoop()
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastNanos = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now

                val current = _uiState.value
                if (!current.isPaused) {
                    val p1Combined = p1TouchInput + p1KeyInput
                    val p2Combined = p2TouchInput + p2KeyInput
                    val next = FightEngine.step(
                        state = current,
                        p1Input = p1Combined,
                        p2Input = p2Combined,
                        dtRaw = dt,
                        onSound = { soundEngine.play(it) }
                    )
                    if (next !== current) {
                        _uiState.value = next
                    }
                }

                // ~60fps frame cadence
                delay(16L)
            }
        }
    }

    fun startTwoPlayerMatch() {
        clearInputs()
        _uiState.update { current ->
            FightEngine.startNewMatch(isSoundEnabled = current.isSoundEnabled)
        }
    }

    fun openHowToPlay() {
        _uiState.update { it.copy(phase = MatchPhase.HOW_TO_PLAY) }
    }

    fun backToStart() {
        clearInputs()
        _uiState.update { current ->
            GameState(
                phase = MatchPhase.START,
                isSoundEnabled = current.isSoundEnabled
            )
        }
    }

    fun togglePause() {
        _uiState.update { current ->
            if (current.phase == MatchPhase.FIGHTING || current.phase == MatchPhase.ROUND_INTRO) {
                current.copy(isPaused = !current.isPaused)
            } else {
                current
            }
        }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    fun toggleSound() {
        _uiState.update { current ->
            val next = !current.isSoundEnabled
            soundEngine.enabled = next
            current.copy(isSoundEnabled = next)
        }
    }

    fun updateTouchInput(player: PlayerId, input: FighterInput) {
        if (player == PlayerId.P1) {
            p1TouchInput = input
        } else {
            p2TouchInput = input
        }
    }

    fun updateKeyInput(player: PlayerId, transform: (FighterInput) -> FighterInput) {
        if (player == PlayerId.P1) {
            p1KeyInput = transform(p1KeyInput)
        } else {
            p2KeyInput = transform(p2KeyInput)
        }
    }

    private fun clearInputs() {
        p1TouchInput = FighterInput()
        p2TouchInput = FighterInput()
        p1KeyInput = FighterInput()
        p2KeyInput = FighterInput()
    }
}
