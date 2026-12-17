package com.vocoinvo.nolcano.ui.screens.games.threeinrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class MatchStatus(
    val attemptId: Long = 0,
    val moves: Int = 0,
    val collected: Int = 0,
    val seconds: Int = 0,
    val assisted: Boolean = false,
)

@HiltViewModel
class ThreeInRowViewModel @Inject constructor() : ViewModel() {
    private var config = ThreeInRowConfig()
    private var level = ThreeInRowLevels.levels.first()
    private val _board = MutableStateFlow<ThreeInRowBoard?>(null)
    val board = _board.asStateFlow()
    private val _selected = MutableStateFlow<Pair<Int, Int>?>(null)
    val selected = _selected.asStateFlow()
    private val _matched = MutableStateFlow<Set<Pair<Int, Int>>>(emptySet())
    val matched = _matched.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _invalidMoveTick = MutableStateFlow(0)
    val invalidMoveTick = _invalidMoveTick.asStateFlow()
    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()
    private val _timeLeft = MutableStateFlow(0)
    val timeLeft = _timeLeft.asStateFlow()
    private val _gameOver = MutableStateFlow<Boolean?>(null)
    val gameOver = _gameOver.asStateFlow()
    private val _status = MutableStateFlow(MatchStatus())
    val status = _status.asStateFlow()
    private var logicJob: Job? = null
    private val active = MutableStateFlow(false)
    private val running
        get() = active.value

    private var elapsed = 0f

    fun setRunning(value: Boolean) {
        active.value = value
    }

    fun start(id: Long, number: Int, random: kotlin.random.Random = kotlin.random.Random.Default) {
        if (_status.value.attemptId == id) return
        logicJob?.cancel()
        level = ThreeInRowLevels.levels[number - 1]
        config =
            ThreeInRowConfig(
                level.size,
                level.size,
                ThreeInRowElementType.entries.take(level.types),
                random,
            )
        // The collection color always belongs to the active palette.
        if (level.color !in config.elementTypes && level.color != null)
            level = level.copy(color = config.elementTypes.last())
        var b = ThreeInRowLogic.generateBoard(config)
        val ice = b.cells.flatten().indices.shuffled(random).take(level.ice).toSet()
        b =
            b.copy(
                cells =
                    b.cells.mapIndexed { r, row ->
                        row.mapIndexed { c, gem ->
                            gem?.copy(ice = if (r * b.columns + c in ice) 1 else 0)
                        }
                    }
            )
        _board.value =
            if (ThreeInRowLogic.hasPossibleMove(b)) b else ThreeInRowLogic.reshuffle(b, config)
        _selected.value = null
        _matched.value = emptySet()
        _busy.value = false
        _score.value = 0
        _gameOver.value = null
        elapsed = 0f
        _status.value = MatchStatus(id, level.moves)
        _timeLeft.value = level.moves
    }

    fun tick(dt: Float) {
        elapsed += dt
        if (elapsed.toInt() != _status.value.seconds)
            _status.value = _status.value.copy(seconds = elapsed.toInt())
    }

    fun clearSelection() {
        _selected.value = null
    }

    fun newGame() {
        start(_status.value.attemptId + 1, level.number)
    }

    fun onCellClick(row: Int, col: Int) {
        val b = _board.value ?: return
        if (!running || _busy.value || _gameOver.value != null) return
        val gem = b.cells[row][col] ?: return
        if (gem.ice > 0) {
            _selected.value = row to col
            return
        }
        if (gem.power > 0) {
            resolve(listOf(row to col), true)
            return
        }
        val old = _selected.value
        if (old == row to col) {
            _selected.value = null
            return
        }
        if (
            old == null ||
                abs(old.first - row) + abs(old.second - col) != 1 ||
                b.cells[old.first][old.second]?.ice != 0
        ) {
            _selected.value = row to col
            return
        }
        _selected.value = null
        val swap = ThreeInRowLogic.swap(b, old, row to col)
        val matches = ThreeInRowLogic.checkMatches(swap)
        if (matches.isEmpty()) {
            _invalidMoveTick.value++
            return
        }
        _board.value = swap
        resolve(matches, true)
    }

    fun bonus(id: String) {
        if (_busy.value || _gameOver.value != null) return
        _status.value = _status.value.copy(assisted = true)
        when (id) {
            "moves" -> {
                _status.value = _status.value.copy(moves = _status.value.moves + 5)
                _timeLeft.value = _status.value.moves
            }
            "shuffle" -> {
                _board.value = ThreeInRowLogic.reshuffle(_board.value!!, config)
                _selected.value = null
            }
            "hammer" -> _selected.value?.let { resolve(listOf(it), false) }
        }
    }

    private suspend fun activeDelay(ms: Int) {
        var left = ms
        while (left > 0) {
            if (!running) active.first { it }
            delay(20)
            if (running) left -= 20
        }
    }

    private fun resolve(initial: List<Pair<Int, Int>>, spendMove: Boolean) {
        if (spendMove) _status.value = _status.value.copy(moves = _status.value.moves - 1)
        _timeLeft.value = _status.value.moves
        _busy.value = true
        logicJob =
            viewModelScope.launch {
                var natural = initial
                var combo = 1
                while (natural.isNotEmpty()) {
                    val b = _board.value ?: break
                    val expanded = ThreeInRowLogic.blast(b, natural)
                    _matched.value = expanded.toSet()
                    activeDelay(180)
                    val collected =
                        expanded.count { (r, c) ->
                            b.cells[r][c]?.let { it.type == level.color && it.ice == 0 } == true
                        }
                    _status.value =
                        _status.value.copy(collected = _status.value.collected + collected)
                    _score.value +=
                        expanded.count { (r, c) -> b.cells[r][c]?.ice == 0 } * 10 * combo
                    var next = ThreeInRowLogic.removeAndFill(b, expanded, config)
                    val creation = ThreeInRowLogic.powerCreation(b, natural)
                    if (creation != null && natural.none { (r, c) -> b.cells[r][c]?.power != 0 }) {
                        val (r, c) = creation.first
                        next =
                            next.copy(
                                cells =
                                    next.cells.mapIndexed { rr, row ->
                                        row.mapIndexed { cc, g ->
                                            if (rr == r && cc == c) g?.copy(power = creation.second)
                                            else g
                                        }
                                    }
                            )
                    }
                    _board.value = next
                    _matched.value = emptySet()
                    activeDelay(200)
                    natural = ThreeInRowLogic.checkMatches(next)
                    combo++
                    if (combo > 50) {
                        _board.value = ThreeInRowLogic.reshuffle(_board.value!!, config)
                        break
                    }
                }
                val b = _board.value!!
                if (!ThreeInRowLogic.hasPossibleMove(b))
                    _board.value = ThreeInRowLogic.reshuffle(b, config)
                val won =
                    _score.value >= level.target &&
                        (level.color == null || _status.value.collected >= level.colorCount) &&
                        _board.value!!.cells.flatten().none { (it?.ice ?: 0) > 0 }
                if (won || _status.value.moves <= 0) _gameOver.value = won
                _busy.value = false
            }
    }
}
