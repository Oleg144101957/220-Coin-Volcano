package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocoinvo.nolcano.model.repo.GameProgressRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class CampaignPage {
    MENU,
    LEVELS,
    SHOP,
    PLAY,
    PAUSE,
    RESULT,
}

data class CampaignUiState(
    val progress: GameProgress = GameProgress(),
    val page: CampaignPage = CampaignPage.MENU,
    val returnPage: CampaignPage = CampaignPage.MENU,
    val attempt: Attempt? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: String? = null,
)

@HiltViewModel(assistedFactory = CampaignViewModel.Factory::class)
class CampaignViewModel
@AssistedInject
constructor(
    @Assisted val definition: CampaignDefinition,
    private val repository: GameProgressRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(definition: CampaignDefinition): CampaignViewModel
    }

    private val _state = MutableStateFlow(CampaignUiState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            try {
                repository.observe(definition.id).collect { progress ->
                    _state.value = _state.value.copy(progress = progress, loading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value =
                    _state.value.copy(
                        loading = true,
                        error = "Unable to read progress. Please try again.",
                    )
            }
        }
    }

    fun page(page: CampaignPage) {
        if (_state.value.busy) return
        val current = _state.value
        val parent =
            if (current.page in listOf(CampaignPage.SHOP, CampaignPage.LEVELS)) current.returnPage
            else current.page
        _state.value = current.copy(page = page, returnPage = parent, error = null)
    }

    fun pause() {
        // Lifecycle pausing must also work while a purchase/consumption is being saved.
        if (_state.value.page == CampaignPage.PLAY)
            _state.value = _state.value.copy(page = CampaignPage.PAUSE)
    }

    fun resume() {
        val s = _state.value
        if (!s.busy && s.attempt != null && s.progress.active == s.attempt)
            _state.value = s.copy(page = CampaignPage.PLAY, error = null)
    }

    fun back() {
        val s = _state.value
        if (s.busy) return
        when (s.page) {
            CampaignPage.PLAY -> pause()
            CampaignPage.PAUSE -> resume()
            CampaignPage.SHOP,
            CampaignPage.LEVELS -> _state.value = s.copy(page = s.returnPage, error = null)

            CampaignPage.RESULT -> page(CampaignPage.MENU)
            CampaignPage.MENU -> Unit
        }
    }

    fun start(level: Int) = action {
        val next =
            repository.update(definition.id) {
                LevelManager.start(it, level, definition.levels.size)
            }
        _state.value =
            _state.value.copy(progress = next, attempt = next.active, page = CampaignPage.PLAY)
    }

    fun finish(attempt: Attempt, outcome: GameOutcome) = action {
        if (
            _state.value.attempt != attempt ||
            _state.value.progress.receipt?.attemptId == attempt.id
        )
            return@action
        val next =
            repository.update(definition.id) {
                RewardManager.finish(it, attempt, definition.levels[attempt.level - 1], outcome)
            }
        if (next.receipt?.attemptId == attempt.id) {
            _state.value = _state.value.copy(progress = next, page = CampaignPage.RESULT)
        }
    }

    fun buy(bonusId: String) = action {
        val bonus = definition.bonuses.first { it.id == bonusId }
        val next = repository.update(definition.id) { ShopManager.buy(it, bonus) }
        _state.value = _state.value.copy(progress = next)
    }

    fun use(attempt: Attempt, bonusId: String, apply: () -> Unit) = action {
        if (_state.value.page != CampaignPage.PLAY || _state.value.attempt != attempt) return@action
        val bonus = definition.bonuses.first { it.id == bonusId }
        var consumed = false
        val next =
            repository.update(definition.id) {
                val updated = ShopManager.consume(it, attempt, bonus)
                consumed = updated != it
                updated
            }
        _state.value = _state.value.copy(progress = next)
        if (consumed) apply()
    }

    private fun action(block: suspend () -> Unit) {
        if (_state.value.loading || _state.value.busy) return
        _state.value = _state.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value =
                    _state.value.copy(
                        error = "Failed to save the action. Please try again.",
                        page =
                            if (_state.value.page == CampaignPage.PLAY) CampaignPage.PAUSE
                            else _state.value.page,
                    )
            } finally {
                _state.value = _state.value.copy(busy = false)
            }
        }
    }
}
