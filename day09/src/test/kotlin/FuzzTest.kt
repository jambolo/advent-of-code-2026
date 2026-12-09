import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class FuzzTest {
    // Random simple loop on a w x h grid as a set of cells in order.
    private fun randomLoop(w: Int, h: Int, rnd: Random): List<Pair<Int, Int>> {
        var loop = mutableListOf<Pair<Int, Int>>()
        val x0 = rnd.nextInt(w - 1); val y0 = rnd.nextInt(h - 1)
        loop += listOf(x0 to y0, x0 + 1 to y0, x0 + 1 to y0 + 1, x0 to y0 + 1)
        repeat(200) {
            val k = rnd.nextInt(loop.size)
            val a = loop[k]; val b = loop[(k + 1) % loop.size]
            val dx = b.first - a.first; val dy = b.second - a.second
            val (px, py) = listOf(-dy to dx, dy to -dx)[rnd.nextInt(2)]
            val c = a.first + px to a.second + py
            val d = b.first + px to b.second + py
            val inside = { p: Pair<Int, Int> -> p.first in 0 until w && p.second in 0 until h }
            if (inside(c) && inside(d) && c !in loop && d !in loop) {
                loop.add(k + 1, c); loop.add(k + 2, d)
            }
        }
        return loop
    }

    private fun boardOf(w: Int, h: Int, loop: List<Pair<Int, Int>>): Board {
        val b = Board(w, h, IntArray(w * h) { BLOCKED })
        for (k in loop.indices) {
            val p = loop[k]
            var t = 0
            for (q in listOf(loop[(k + 1) % loop.size], loop[(k - 1 + loop.size) % loop.size])) {
                t = t or when (q.first - p.first to q.second - p.second) {
                    1 to 0 -> RIGHT; -1 to 0 -> LEFT; 0 to 1 -> DOWN; else -> UP
                }
            }
            b[p.first, p.second] = t
        }
        return b
    }

    @Test
    fun randomBoardsSolve() {
        repeat(20000) { seed ->
            val rnd = Random(seed)
            val w = 3 + rnd.nextInt(12); val h = 3 + rnd.nextInt(12)
            val loop = randomLoop(w, h, rnd)
            val solved = boardOf(w, h, loop)
            val board = solved.copy()
            val keep = loop[rnd.nextInt(loop.size)]
            for (p in loop) if (p != keep && rnd.nextDouble() < 0.6) board[p.first, p.second] = BROKEN
            val start = board.toList()
            initLoops(board)
            val result = search(board, brokenCells(board))
            assertNotNull(result, "seed $seed: no solution\n${start.chunked(w).joinToString("\n") { r -> r.joinToString("") { toSymbol(it).toString() } }}")
            validateSolution(result)
            assertTrue(boardHasOneLoop(result), "seed $seed: not one loop")
            assertTrue(result.indices.all { start[it] != BROKEN || traceIsValid(result[it]) }, "seed $seed: unfilled")
            assertTrue(result.indices.all { start[it] == BROKEN || start[it] == result[it] }, "seed $seed: fixed changed")
        }
    }

    @Test
    fun failedSearchRestoresState() {
        repeat(5000) { seed ->
            val rnd = Random(seed)
            val w = 3 + rnd.nextInt(6); val h = 3 + rnd.nextInt(6)
            val board = Board(w, h, IntArray(w * h) { if (rnd.nextDouble() < 0.7) BROKEN else BLOCKED })
            val t0 = rnd.nextInt(w * h)
            board[t0] = listOf(3, 5, 6, 9, 10, 12)[rnd.nextInt(6)]
            if ((openDirections(board.x(t0), board.y(t0), board) and board[t0]) != board[t0]) return@repeat
            val start = board.toList()
            initLoops(board)
            val loopsStart = loops.toList()
            val open = brokenCells(board)
            val result = search(board, open)
            if (result == null) {
                assertEquals(start, board.toList(), "seed $seed: board not restored")
                assertEquals(start.indices.filter { start[it] == BROKEN }.toSet(), open.toSet(), "seed $seed: open list not restored")
                val ends = start.indices.filter { traceIsValid(start[it]) }
                assertEquals(ends.map { loopsStart[it] }, ends.map { loops[it] }, "seed $seed: loops not restored")
            } else {
                validateSolution(result)
                assertTrue(boardHasOneLoop(result), "seed $seed: not one loop")
            }
        }
    }
}
