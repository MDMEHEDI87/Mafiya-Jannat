package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.ChoiceRepository
import com.example.model.ProposalChoice
import com.example.model.StoryCatalog
import com.example.model.TouchBurst
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class ExperienceUiState(
    val isLoading: Boolean = true,
    val currentSceneNumber: Int = 1,
    val selectedChoice: ProposalChoice = ProposalChoice.NONE,
    val isSoundEnabled: Boolean = false,
    val touchBursts: List<TouchBurst> = emptyList(),
)

class ExperienceViewModel(application: Application) : AndroidViewModel(application) {

    private val choiceRepository = ChoiceRepository(application.applicationContext)
    private val soundEngine = SoundEngine()
    private val burstIdGenerator = AtomicLong(1L)

    private val _uiState = MutableStateFlow(ExperienceUiState())
    val uiState: StateFlow<ExperienceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val persistedChoice = choiceRepository.savedChoice.first()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    selectedChoice = persistedChoice,
                    currentSceneNumber = if (persistedChoice != ProposalChoice.NONE) 10 else 1,
                )
            }
        }
    }

    fun advanceToNextScene() {
        val current = _uiState.value.currentSceneNumber
        if (current >= 9) return
        val nextScene = (current + 1).coerceAtMost(StoryCatalog.scenes.size)
        _uiState.update { it.copy(currentSceneNumber = nextScene) }
        if (nextScene == 9) {
            soundEngine.playQuestionReveal()
        } else {
            soundEngine.playTransitionChime()
        }
    }

    fun goBackOneScene() {
        val state = _uiState.value
        if (state.selectedChoice != ProposalChoice.NONE) return
        if (state.currentSceneNumber in 2..9) {
            _uiState.update { it.copy(currentSceneNumber = it.currentSceneNumber - 1) }
            soundEngine.playGentleTap()
        }
    }

    fun selectProposalChoice(choice: ProposalChoice) {
        if (choice == ProposalChoice.NONE) return
        _uiState.update {
            it.copy(
                selectedChoice = choice,
                currentSceneNumber = 10,
            )
        }
        soundEngine.playEndingChime(choice)
        viewModelScope.launch {
            choiceRepository.saveChoice(choice)
        }
    }

    fun toggleSound() {
        val nextEnabled = !_uiState.value.isSoundEnabled
        _uiState.update { it.copy(isSoundEnabled = nextEnabled) }
        soundEngine.setEnabled(nextEnabled)
        if (nextEnabled) {
            soundEngine.playGentleTap()
        }
    }

    fun spawnTouchBurst(x: Float, y: Float) {
        val now = System.currentTimeMillis()
        val id = burstIdGenerator.getAndIncrement()
        val burst = TouchBurst(
            id = id,
            x = x,
            y = y,
            createdAtMillis = now,
            seed = id.toInt(),
        )
        _uiState.update { state ->
            val trimmed = (state.touchBursts + burst).takeLast(6)
            state.copy(touchBursts = trimmed)
        }
        soundEngine.playSparkle()
    }

    fun pruneExpiredBursts(nowMillis: Long) {
        _uiState.update { state ->
            val active = state.touchBursts.filter { nowMillis - it.createdAtMillis < 1100L }
            if (active.size == state.touchBursts.size) state else state.copy(touchBursts = active)
        }
    }

    fun onAppPaused() {
        soundEngine.onForegroundChanged(inForeground = false)
    }

    fun onAppResumed() {
        soundEngine.onForegroundChanged(inForeground = true)
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
