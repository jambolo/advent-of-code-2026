// Day 9

import aoc.readCharGrid
import aoc.setup
//import javax.swing.DefaultListSelectionModel

// Row-major grid of traces
class Board(val width: Int, val height: Int, private val cells: IntArray) {
    init {
        require(cells.size == width * height) { "Expected ${width * height} cells, got ${cells.size}" }
    }

    val indices: IntRange get() = cells.indices

        fun index(x: Int, y: Int): Int = x + y * width
    fun x(i: Int): Int = i % width
    fun y(i: Int): Int = i / width

    operator fun get(i: Int): Int = cells[i]
    operator fun set(i: Int, trace: Int) { cells[i] = trace }
    operator fun get(x: Int, y: Int): Int = cells[index(x, y)]
    operator fun set(x: Int, y: Int, trace: Int) { cells[index(x, y)] = trace }

    fun neighbors(i: Int) : List<Int> {
        val x = x(i)
        val y = y(i)
        return listOfNotNull(
            (i + 1).takeIf { x < width - 1 },
            (i - width).takeIf { y > 0 },
            (i - 1).takeIf { x > 0 },
            (i + width).takeIf { y < height - 1 })
    }
    // Index offset of the neighbor in direction dir
    fun offset(dir: Int): Int = when (dir) {
        RIGHT -> 1
        UP -> -width
        LEFT -> -1
        else -> width
    }

    fun neighbors(x: Int, y:Int): List<Int> = neighbors(index(x, y))

    fun copy(): Board = Board(width, height, cells.copyOf())
    fun toList(): List<Int> = cells.toList()
}

typealias OpenList = MutableList<Int>   // Board indexes

var loops = IntArray(0)   // for tracking loops

const val RIGHT = 0b0001
const val UP = 0b0010
const val LEFT = 0b0100
const val DOWN = 0b1000
val DIRECTIONS = intArrayOf(RIGHT, UP, LEFT, DOWN)
const val BLOCKED = 0   // Meaning of 0 connections depends on context
const val OPEN = 0   // Meaning of 0 connections depends on context
const val BROKEN = 16   //  out-of-bounds trace value indicates no value
const val TRACE_SYMBOLS = "#??L?-J??F|?7???."

fun hasRight(t: Int): Boolean = (t and RIGHT) == RIGHT
fun hasUp(t: Int): Boolean = (t and UP) == UP
fun hasLeft(t: Int): Boolean = (t and LEFT) == LEFT
fun hasDown(t: Int): Boolean = (t and DOWN) == DOWN

fun removeElement(list: OpenList, i: Int) {
    list[i] = list.last()
    list.removeLast()
}

val BASE_PRINT_TIMES: List<Long> = listOf( 0, 0, 0, 11, 0, 3, 13, 0, 0, 5, 2, 0, 7, 0, 0, 0, 0 )

fun traceIsValid(trace: Int): Boolean = BASE_PRINT_TIMES[trace] != 0L

fun openDirections(x: Int, y: Int, board: Board): Int {
    var unblocked = RIGHT or UP or LEFT or DOWN
    if (x == board.width - 1 || board[x + 1, y] == BLOCKED || (board[x + 1, y] != BROKEN && !hasLeft(board[x + 1, y])))
        unblocked = unblocked and RIGHT.inv()
    if (y == 0 || board[x, y - 1] == BLOCKED || (board[x, y - 1] != BROKEN && !hasDown(board[x, y - 1])))
        unblocked = unblocked and UP.inv()
    if (x == 0 || board[x - 1, y] == BLOCKED || (board[x - 1, y] != BROKEN && !hasRight(board[x - 1, y])))
        unblocked = unblocked and LEFT.inv()
    if (y == board.height - 1 || board[x, y + 1] == BLOCKED || (board[x, y + 1] != BROKEN && !hasUp(board[x, y + 1])))
        unblocked = unblocked and DOWN.inv()

    return unblocked
}

fun connectedDirections(x: Int, y: Int, board: Board): Int {
    var connected = RIGHT or UP or LEFT or DOWN
    if (x == board.width - 1 || !hasLeft(board[x + 1, y]))
        connected = connected and RIGHT.inv()
    if (y == 0 || !hasDown(board[x, y - 1]))
        connected = connected and UP.inv()
    if (x == 0 || !hasRight(board[x - 1, y]))
        connected = connected and LEFT.inv()
    if (y == board.height - 1 || !hasUp(board[x, y + 1]))
        connected = connected and DOWN.inv()
    return connected

}

fun deduceTrace(x: Int, y: Int, board: Board): Int {
    require(board[x, y] == BROKEN)

    // First deduce based on exactly two open directions
    val unblocked = openDirections(x, y, board)
    if (traceIsValid(unblocked))
        return unblocked

    // Otherwise, just return connected directions
    return connectedDirections(x, y, board)
}

fun toSymbol(trace: Int): Char = TRACE_SYMBOLS[trace]
fun basePrintTime(trace: Int): Long = BASE_PRINT_TIMES[trace]
fun positionFactor(x: Int, y: Int): Long = 1L + x * 1000L + y
fun toTrace(symbol: Char): Int {
    return when (symbol) {
        '#' -> 0
        'L' -> UP or RIGHT
        '-' -> LEFT or RIGHT
        'J' -> UP or LEFT
        'F' -> DOWN or RIGHT
        '|' -> UP or DOWN
        '7' -> DOWN or LEFT
        else -> BROKEN
    }
}

fun printBoard(board: Board) {
    for (y in 0 until board.height) {
        for (x in 0 until board.width) {
            print(toSymbol(board[x, y]))
        }
        println("")
    }
}

fun computeTotalPrintTime(board: Board): Long =
    board.indices.sumOf { positionFactor(board.x(it), board.y(it)) * basePrintTime(board[it]) }

fun buildBoard(symbols: List<List<Char>>): Board =
    Board(symbols[0].size, symbols.size, symbols.flatMap { row -> row.map(::toTrace) }.toIntArray())

fun deduceTraces(board: Board, openList: OpenList): MutableList<Int>? {
    val undo: MutableList<Int> = mutableListOf()
    val checkSet = openList.toMutableSet()
    while (checkSet.isNotEmpty()) {
        val index = checkSet.first()
        checkSet.remove(index)
        val trace = deduceTrace(board.x(index), board.y(index), board)
        if (traceIsValid(trace)) {
            board[index] = trace
            openList.remove(index)
            undo += index
            // If any neighbors are now invalid, then abort
            if (board.neighbors(index).filter{ n -> board[n] == BROKEN }.any { invalidBrokenCell(board, it) }) {
                restoreState(board, openList, loops, undo)
                return null
            }
            // Update and check for premature loops
            if (updateLoops(board, index) && openList.isNotEmpty()) {
                restoreState(board, openList, loops, undo)
                return null
            }
            checkSet += board.neighbors(index).filter { n -> board[n] == BROKEN }
        }
    }
    return undo
}

fun brokenCells(board: Board): OpenList =
    board.indices.filter { board[it] == BROKEN }.toMutableList()

fun solvePart1(board: Board): Long {
    initLoops(board)
    val openList = brokenCells(board)

    // Deduce as many traces as possible
    deduceTraces(board, openList)

//    println("Final board:")
//    printBoard(board)
    return computeTotalPrintTime(board)
}

// Returns true if it if it is open on fewer than 2 sides (A trace needs 2), or if it is adjacent to more than 2
// connections (A trace con only connect 2).
fun invalidBrokenCell(board: Board, index: Int): Boolean {
    val x = board.x(index)
    val y = board.y(index)

    // Invalid if it is open on fewer than 2 sides (A trace needs 2)
    val o = openDirections(x, y, board)
    if (o.countOneBits() < 2)
        return true

    // Invalid if it is adjacent to more than 2 connections (A trace can only connect 2)
    val connected = connectedDirections(x, y, board)
    return (connected.countOneBits() > 2)
}

// Follow the loop from the first trace and check that it passes through every trace on the board.
fun boardHasOneLoop(board: Board): Boolean {
    val traceCount = board.indices.count { board[it] != BLOCKED }
    val start = board.indices.firstOrNull { board[it] != BLOCKED } ?: return false
    val steps = listOf(RIGHT to (1 to 0), UP to (0 to -1), LEFT to (-1 to 0), DOWN to (0 to 1))
    var previous = -1
    var current = start
    var length = 0
    do {
        val trace = board[current]
        val x = board.x(current)
        val y = board.y(current)
        val next = steps
            .filter { (dir, _) -> (trace and dir) != 0 }
            .map { (_, d) -> board.index(x + d.first, y + d.second) }
            .first { it != previous }
        previous = current
        current = next
        ++length
    } while (current != start && length < traceCount)
    return current == start && length == traceCount
}

// Return the cells in undo to the open list and undo their loop-end links, newest first, clearing each cell as it is undone.
fun restoreState(board: Board, openList: OpenList, loops: IntArray, undo: List<Int>) {
    openList += undo
    undo.asReversed().forEach {
        unlinkTrace(board, loops, it)
        board[it] = BROKEN
    }
}

// Undo the loop-end links added when the trace at c was placed.
fun unlinkTrace(board: Board, loops: IntArray, c: Int) {
    val connected = connectedDirections(board.x(c), board.y(c), board) and board[c]
    for (dir in DIRECTIONS) {
        if ((connected and dir) == 0) continue
        val n = c + board.offset(dir)
        // A neighbor connected only to c was a path by itself, so it is its own far end
        if (connectedDirections(board.x(n), board.y(n), board).countOneBits() == 1)
            loops[n] = n
        else
            loops[loops[n]] = n
    }
}

// Link the far ends of the paths joined by the trace at index. Returns true if the trace closes a loop.
fun updateLoops(board: Board, index: Int): Boolean {
    val trace = board[index]
    val connected = connectedDirections(board.x(index), board.y(index), board) and trace
    // Neighbor and far end of the path on each side; the far end is the cell itself if nothing connects on that side
    var n2 = -1
    var e1 = -1
    var e2 = -1
    for (dir in DIRECTIONS) {
        if ((trace and dir) == 0) continue
        val n = index + board.offset(dir)
        val e = if ((connected and dir) != 0) loops[n] else index
        if (e1 < 0) e1 = e else { n2 = n; e2 = e }
    }
    if (connected == trace && e1 == n2)
        return true
    loops[e1] = e2
    loops[e2] = e1
    return false
}

// Link the path ends of the board's initial traces.
fun initLoops(board: Board) {
    val placed = Board(board.width, board.height, IntArray(board.width * board.height) { BROKEN })
    loops = IntArray(board.width * board.height) { it }
    board.indices.filter { traceIsValid(board[it]) }.forEach {
        placed[it] = board[it]
        updateLoops(placed, it)
    }
}

fun search(board: Board, openList: OpenList): Board? {
    // Deduce as many traces as possible to reduce the search. If null is returned then the board is invalid
    val undo = deduceTraces(board, openList) ?: return null

    //If the board is filled, then the solution is found.
    if (openList.isEmpty()) {
        return board
    }

    // Find the cell in the open list that is adjacent to a cell with a connection and has the fewest number of open
    // directions. Note, all cells in the open list must be adjacent to 0 or 1 cells with connections. All cells
    // adjacent to 2 connections have already been filled. If there are any cells adjacent to 3 or 4, then the board
    // validator would have caught it.
    val i = openList.indices
        .filter { connectedDirections(board.x(openList[it]), board.y(openList[it]), board) != OPEN }
        .minByOrNull { openDirections(board.x(openList[it]), board.y(openList[it]), board).countOneBits() }
        ?: -1
    // No cells adjacent to a connection indicates an invalid board
    if (i < 0) {
        restoreState(board, openList, loops, undo)
        return null
    }

    val index = openList[i]
    removeElement(openList, i)
    undo += index   // Save for potential undo
    
    val x = board.x(index)
    val y = board.y(index)
    val connection = connectedDirections(x, y, board)
    require(connection.countOneBits() == 1)

    // For each open direction, search with a trace in that direction and return true if it is a solution
    val unblocked = openDirections(x, y, board)
    val result = listOf(RIGHT, UP, LEFT, DOWN)
        .filter { it != connection && (unblocked and it) != 0 }
        .firstNotNullOfOrNull { dir ->
            board[index] = connection or dir
            when {
                // Abort if any neighbors become invalid
                board.neighbors(index).any { board[it] == BROKEN && invalidBrokenCell(board, it) } -> null
                // Abort on a premature loop
                updateLoops(board, index) && openList.isNotEmpty() -> null
                // See if this is part of a solution; if not, undo this try's loop links
                else -> search(board, openList).also { if (it == null) unlinkTrace(board, loops, index) }
            }
        }

    // If the search failed, then undo the changes before returning
    if (result == null) {
        restoreState(board, openList, loops, undo)
    }
    return result
}

fun validateSolution(board: Board) {
    for (y in 0 until board.height) {
        for (x in 0 until board.width) {
            val trace = board[x, y]
            require(trace == BLOCKED || traceIsValid(trace)) {"Invalid trace ($x, $y)"}
            if (hasRight(trace))
                require(x < board.width - 1 && hasLeft(board[x + 1, y])) {"Invalid right trace connection at ($x, $y)"}
            if (hasUp(trace))
                require(y > 0 && hasDown(board[x, y - 1])) {"Invalid up trace connection at ($x, $y)"}
            if (hasLeft(trace))
                require(x > 0 && hasRight(board[x - 1, y])) {"Invalid left trace connection at ($x, $y)"}
            if (hasDown(trace))
                require((y < board.height - 1) && hasUp(board[x, y + 1])) {"Invalid down trace connection at ($x, $y)"}
        }
    }
}

fun solvePart2(board: Board): Long {
    initLoops(board)
    val openList = brokenCells(board)
    return search(board, openList)
        ?.also(::printBoard)
        ?.also(::validateSolution)
        ?.let(::computeTotalPrintTime)
        ?: 0
}


fun main(args: Array<String>) {
    val config = setup(9, args)
    val symbols = readCharGrid(config.inputFile)
    val board = buildBoard(symbols)
    val answer = if (config.part == 1) solvePart1(board) else solvePart2(board)
    println("Answer: $answer")
}

