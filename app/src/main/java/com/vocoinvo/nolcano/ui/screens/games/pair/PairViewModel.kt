package com.vocoinvo.nolcano.ui.screens.games.pair

import androidx.lifecycle.ViewModel
import com.vocoinvo.nolcano.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class GameState {
    Playing,
    Won,
    Lost,
}

data class CardUiModel(val imgRes: Int, val matched: Boolean = false)

data class PairUiState(
    val gameState: GameState = GameState.Playing,
    val timeLeft: Int = 60,
    val attemptId: Long = 0,
    val columns: Int = 4,
    val preview: Boolean = false,
    val mistakes: Int = 0,
    val cards: List<CardUiModel> = emptyList(),
    val selected: List<Int> = emptyList(),
    val isChecking: Boolean = false,

    // effect triggers for animations
    val mismatchToken: Int = 0,
    val matchToken: Int = 0,
    val lastMismatch: List<Int> = emptyList(),
    val lastMatch: List<Int> = emptyList(),
)

@HiltViewModel
class PairViewModel @Inject constructor() : ViewModel() {

    private val cardTypes =
        listOf(
            R.drawable.cv_1,
            R.drawable.cv_2,
            R.drawable.cv_3,
            R.drawable.cv_4,
            R.drawable.cv_5,
            R.drawable.cv_6,
            R.drawable.cv_7,
            R.drawable.cv_8,
            R.drawable.cv_coin
        )

    private val _uiState = MutableStateFlow(PairUiState())
    val uiState: StateFlow<PairUiState> = _uiState

    private var config = PairConfig.levels.first()
    private var elapsed = 0f
    private var checking = 0f
    private var preview = 0f
    var assisted = false
        private set

    fun start(id: Long, level: Int, random: kotlin.random.Random = kotlin.random.Random.Default) {
        if (_uiState.value.attemptId == id) return
        config = PairConfig.levels[level - 1]
        elapsed = 0f
        checking = 0f
        assisted = false
        preview = config.preview
        val types = cardTypes.shuffled(random).take(config.pairs)
        _uiState.value =
            PairUiState(
                attemptId = id,
                columns = config.columns,
                timeLeft = config.seconds,
                preview = preview > 0,
                cards = (types + types).shuffled(random).map { CardUiModel(it) },
            )
    }

    fun resetGame() {
        start(_uiState.value.attemptId + 1, config.number)
    }

    fun tick(dt: Float) {
        if (_uiState.value.gameState != GameState.Playing) return
        if (preview > 0) {
            preview -= dt
            if (preview <= 0) _uiState.update { it.copy(preview = false) }
            return
        }
        if (checking > 0) {
            checking -= dt
            if (checking <= 0)
                _uiState.update { it.copy(selected = emptyList(), isChecking = false) }
        }
        elapsed += dt
        if (elapsed >= 1) {
            elapsed -= 1
            val left = (_uiState.value.timeLeft - 1).coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    timeLeft = left,
                    gameState = if (left == 0) GameState.Lost else it.gameState,
                )
            }
        }
    }

    fun bonus(id: String) {
        if (_uiState.value.gameState != GameState.Playing || _uiState.value.isChecking) return
        assisted = true
        when (id) {
            "time" -> _uiState.update { it.copy(timeLeft = it.timeLeft + 15) }
            "peek" -> {
                preview = 2f
                _uiState.update { it.copy(preview = true) }
            }

            "pair" -> {
                val cards = _uiState.value.cards
                val first = cards.indexOfFirst { !it.matched }
                if (first < 0) return
                val second =
                    cards.indices.first {
                        it != first && !cards[it].matched && cards[it].imgRes == cards[first].imgRes
                    }
                checkPair(first, second)
            }
        }
    }

    fun onCardClick(index: Int) {
        val s = _uiState.value
        if (s.gameState != GameState.Playing) return
        if (s.isChecking || s.preview) return
        if (index !in s.cards.indices) return

        val card = s.cards[index]
        if (card.matched) return
        if (index in s.selected) return
        if (s.selected.size >= 2) return

        val newSelected = s.selected + index

        _uiState.update { it.copy(selected = newSelected) }

        if (newSelected.size == 2) {
            checkPair(newSelected[0], newSelected[1])
        }
    }

    private fun checkPair(first: Int, second: Int) {
        val s = _uiState.value
        val cards = s.cards
        if (first !in cards.indices || second !in cards.indices) return

        if (cards[first].imgRes == cards[second].imgRes) {
            // MATCH
            val newCards =
                cards.toMutableList().apply {
                    this[first] = this[first].copy(matched = true)
                    this[second] = this[second].copy(matched = true)
                }

            val allMatched = newCards.all { it.matched }

            _uiState.update {
                it.copy(
                    cards = newCards,
                    selected = emptyList(),
                    lastMatch = listOf(first, second),
                    matchToken = it.matchToken + 1,
                    gameState = if (allMatched) GameState.Won else it.gameState,
                )
            }
        } else {
            // MISMATCH
            _uiState.update {
                it.copy(
                    isChecking = true,
                    lastMismatch = listOf(first, second),
                    mismatchToken = it.mismatchToken + 1,
                )
            }

            val mistakes = s.mistakes + 1
            _uiState.update {
                it.copy(
                    mistakes = mistakes,
                    gameState =
                        if (config.maxMistakes != null && mistakes >= config.maxMistakes!!)
                            GameState.Lost
                        else it.gameState,
                )
            }
            checking = 0.52f
        }
    }
}
