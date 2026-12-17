package com.vocoinvo.nolcano.ui.screens.games.threeinrow

import com.vocoinvo.nolcano.R
import kotlin.math.abs

data class Gem(val id: Long, val type: ThreeInRowElementType, val power: Int = 0, val ice: Int = 0)

data class ThreeInRowBoard(val rows: Int, val columns: Int, val cells: List<List<Gem?>>)

data class ThreeInRowConfig(
    val rows: Int = 8,
    val columns: Int = 8,
    val elementTypes: List<ThreeInRowElementType> = ThreeInRowElementType.defaultTypes,
    val random: kotlin.random.Random = kotlin.random.Random.Default,
)

enum class ThreeInRowElementType(val imageRes: Int) {
    RED(R.drawable.cv_1),
    BLUE(R.drawable.cv_2),
    GREEN(R.drawable.cv_3),
    YELLOW(R.drawable.cv_4),
    PURPLE(R.drawable.cv_5),
    ORANGE(R.drawable.cv_6);

    companion object {
        val defaultTypes = listOf(RED, BLUE, GREEN, YELLOW, PURPLE, ORANGE)
    }
}

object ThreeInRowLogic {
    private var gemIdCounter = 0L

    private fun nextGemId() = gemIdCounter++

    fun swap(board: ThreeInRowBoard, from: Pair<Int, Int>, to: Pair<Int, Int>): ThreeInRowBoard {
        val (fx, fy) = from
        val (tx, ty) = to
        if (abs(fx - tx) + abs(fy - ty) != 1) return board

        val newCells = board.cells.map { it.toMutableList() }
        val temp = newCells[fx][fy]
        newCells[fx][fy] = newCells[tx][ty]
        newCells[tx][ty] = temp
        return board.copy(cells = newCells)
    }

    fun checkMatches(board: ThreeInRowBoard): List<Pair<Int, Int>> {
        val matches = mutableSetOf<Pair<Int, Int>>()
        val rows = board.rows
        val cols = board.columns
        val cells = board.cells

        for (i in 0 until rows) {
            var count = 1
            for (j in 1 until cols) {
                if (cells[i][j]?.type == cells[i][j - 1]?.type && cells[i][j]?.type != null) {
                    count++
                } else {
                    if (count >= 3) for (k in j - count until j) matches.add(i to k)
                    count = 1
                }
            }
            if (count >= 3) for (k in cols - count until cols) matches.add(i to k)
        }

        for (j in 0 until cols) {
            var count = 1
            for (i in 1 until rows) {
                if (cells[i][j]?.type == cells[i - 1][j]?.type && cells[i][j]?.type != null) {
                    count++
                } else {
                    if (count >= 3) for (k in i - count until i) matches.add(k to j)
                    count = 1
                }
            }
            if (count >= 3) for (k in rows - count until rows) matches.add(k to j)
        }

        return matches.toList()
    }

    fun removeAndFill(
        board: ThreeInRowBoard,
        matches: List<Pair<Int, Int>>,
        config: ThreeInRowConfig,
    ): ThreeInRowBoard {
        val rows = board.rows
        val cols = board.columns
        val cells = board.cells.map { it.toMutableList() }

        for ((i, j) in matches) cells[i][j] =
            cells[i][j]?.let { if (it.ice > 0) it.copy(ice = it.ice - 1) else null }

        for (j in 0 until cols) {
            var empty = rows - 1
            for (i in (rows - 1) downTo 0) {
                if (cells[i][j] != null) {
                    cells[empty][j] = cells[i][j]
                    if (empty != i) cells[i][j] = null
                    empty--
                }
            }
            for (i in empty downTo 0) {
                val type = config.elementTypes.random(config.random)
                cells[i][j] = Gem(id = nextGemId(), type = type)
            }
        }

        return board.copy(cells = cells)
    }

    fun generateBoard(config: ThreeInRowConfig): ThreeInRowBoard {
        require(config.rows >= 3 && config.columns >= 3 && config.elementTypes.distinct().size >= 3)
        while (true) {
            val board = generateNoMatchBoard(config)
            if (hasPossibleMove(board)) return board
        }
    }

    fun reshuffle(board: ThreeInRowBoard, config: ThreeInRowConfig): ThreeInRowBoard {
        val types = board.cells.flatten().filterNotNull().toMutableList()
        if (types.isEmpty()) return generateBoard(config)

        repeat(200) {
            types.shuffle(config.random)
            var idx = 0
            val newCells =
                List(board.rows) {
                    MutableList<Gem?>(board.columns) {
                        val type = types[idx++]
                        type
                    }
                }
            val candidate = board.copy(cells = newCells.map { it.toList() })
            if (checkMatches(candidate).isEmpty() && hasPossibleMove(candidate)) return candidate
        }
        val features = board.cells.flatten().filterNotNull().filter { it.ice > 0 || it.power > 0 }
        while (true) {
            val fresh = generateBoard(config)
            val decorated = fresh.cells.map { it.toMutableList() }
            val slots = (0 until board.rows * board.columns).shuffled(config.random)
            features.forEachIndexed { i, feature ->
                val r = slots[i] / board.columns
                val c = slots[i] % board.columns
                decorated[r][c] = decorated[r][c]?.copy(ice = feature.ice, power = feature.power)
            }
            val candidate = fresh.copy(cells = decorated)
            if (hasPossibleMove(candidate)) return candidate
        }
    }

    fun hasPossibleMove(board: ThreeInRowBoard): Boolean {
        val rows = board.rows
        val cols = board.columns

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (
                    c + 1 < cols && board.cells[r][c]?.ice == 0 && board.cells[r][c + 1]?.ice == 0
                ) {
                    val swapped = swap(board, r to c, r to (c + 1))
                    if (checkMatches(swapped).isNotEmpty()) return true
                }
                if (
                    r + 1 < rows && board.cells[r][c]?.ice == 0 && board.cells[r + 1][c]?.ice == 0
                ) {
                    val swapped = swap(board, r to c, (r + 1) to c)
                    if (checkMatches(swapped).isNotEmpty()) return true
                }
            }
        }
        return false
    }

    /** Returns the actual 4-line or 5/T/L intersection, rather than counting unrelated triples. */
    fun powerCreation(
        board: ThreeInRowBoard,
        matches: Collection<Pair<Int, Int>>,
    ): Pair<Pair<Int, Int>, Int>? {
        val positions = matches.toSet()
        var line: Pair<Int, Int>? = null
        for ((r, c) in positions) {
            val gem = board.cells[r][c] ?: continue
            if (gem.ice > 0) continue
            fun count(dr: Int, dc: Int): Int {
                var rr = r + dr
                var cc = c + dc
                var n = 0
                while ((rr to cc) in positions && board.cells[rr][cc]?.type == gem.type) {
                    n++
                    rr += dr
                    cc += dc
                }
                return n
            }
            val horizontal = 1 + count(0, -1) + count(0, 1)
            val vertical = 1 + count(-1, 0) + count(1, 0)
            if (maxOf(horizontal, vertical) >= 5 || horizontal >= 3 && vertical >= 3)
                return (r to c) to 2
            if (maxOf(horizontal, vertical) >= 4) line = r to c
        }
        return line?.let { it to 1 }
    }

    fun blast(board: ThreeInRowBoard, initial: Collection<Pair<Int, Int>>): List<Pair<Int, Int>> {
        val result = initial.toMutableSet()
        val pending = ArrayDeque(initial)
        while (pending.isNotEmpty()) {
            val (r, c) = pending.removeFirst()
            val gem = board.cells[r][c] ?: continue
            val extra =
                when (gem.power) {
                    1 -> (0 until board.columns).map { r to it }
                    2 -> (r - 1..r + 1).flatMap { rr -> (c - 1..c + 1).map { cc -> rr to cc } }
                    else -> emptyList()
                }
            for (p in extra) if (
                p.first in 0 until board.rows && p.second in 0 until board.columns && result.add(p)
            )
                pending.add(p)
        }
        return result.toList()
    }

    private fun generateNoMatchBoard(config: ThreeInRowConfig): ThreeInRowBoard {
        val rows = config.rows
        val cols = config.columns
        val types = config.elementTypes

        val cells = MutableList(rows) { MutableList<Gem?>(cols) { null } }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val forbidden = mutableSetOf<ThreeInRowElementType>()

                if (c >= 2) {
                    val t1 = cells[r][c - 1]?.type
                    val t2 = cells[r][c - 2]?.type
                    if (t1 != null && t1 == t2) forbidden.add(t1)
                }

                if (r >= 2) {
                    val t1 = cells[r - 1][c]?.type
                    val t2 = cells[r - 2][c]?.type
                    if (t1 != null && t1 == t2) forbidden.add(t1)
                }

                val available = types.filterNot { it in forbidden }.ifEmpty { types }
                val type = available.random(config.random)
                cells[r][c] = Gem(id = nextGemId(), type = type)
            }
        }

        return ThreeInRowBoard(rows = rows, columns = cols, cells = cells.map { it.toList() })
    }
}
