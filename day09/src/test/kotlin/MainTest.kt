import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MainTest {
    private fun board(vararg rows: String): Board = buildBoard(rows.map { it.toList() })

    @Test
    fun directionPredicates() {
        val t = RIGHT or UP
        assertTrue(hasRight(t))
        assertTrue(hasUp(t))
        assertFalse(hasLeft(t))
        assertFalse(hasDown(t))
        assertTrue(hasLeft(LEFT or DOWN))
        assertTrue(hasDown(LEFT or DOWN))
        assertFalse(hasRight(BROKEN))
    }

    @Test
    fun removeElementSwapsInLast() {
        val list: OpenList = mutableListOf(0, 1, 2, 3)
        removeElement(list, 1)
        assertEquals(listOf(0, 3, 2), list)
        removeElement(list, 2)
        assertEquals(listOf(0, 3), list)
    }

    @Test
    fun removeElementSingle() {
        val list: OpenList = mutableListOf(5)
        removeElement(list, 0)
        assertTrue(list.isEmpty())
    }

    @Test
    fun traceIsValidOnlyForTwoDirectionTraces() {
        val valid = setOf(UP or RIGHT, LEFT or RIGHT, UP or LEFT, DOWN or RIGHT, UP or DOWN, DOWN or LEFT)
        for (t in 0..BROKEN) assertEquals(t in valid, traceIsValid(t), "trace $t")
    }

    @Test
    fun toTraceMapsSymbols() {
        assertEquals(BLOCKED, toTrace('#'))
        assertEquals(UP or RIGHT, toTrace('L'))
        assertEquals(LEFT or RIGHT, toTrace('-'))
        assertEquals(UP or LEFT, toTrace('J'))
        assertEquals(DOWN or RIGHT, toTrace('F'))
        assertEquals(UP or DOWN, toTrace('|'))
        assertEquals(DOWN or LEFT, toTrace('7'))
        assertEquals(BROKEN, toTrace('.'))
        assertEquals(BROKEN, toTrace('x'))
    }

    @Test
    fun toSymbolRoundTrips() {
        for (c in "#L-JF|7.") assertEquals(c, toSymbol(toTrace(c)))
    }

    @Test
    fun basePrintTimes() {
        assertEquals(11L, basePrintTime(toTrace('L')))
        assertEquals(3L, basePrintTime(toTrace('-')))
        assertEquals(13L, basePrintTime(toTrace('J')))
        assertEquals(5L, basePrintTime(toTrace('F')))
        assertEquals(2L, basePrintTime(toTrace('|')))
        assertEquals(7L, basePrintTime(toTrace('7')))
        assertEquals(0L, basePrintTime(toTrace('#')))
        assertEquals(0L, basePrintTime(toTrace('.')))
    }

    @Test
    fun positionFactors() {
        assertEquals(1L, positionFactor(0, 0))
        assertEquals(2004L, positionFactor(2, 3))
    }

    @Test
    fun buildBoardConvertsRows() {
        val b = board("#L", "7.", "|-")
        assertEquals(2, b.width)
        assertEquals(3, b.height)
        assertEquals(listOf(BLOCKED, UP or RIGHT, DOWN or LEFT, BROKEN, UP or DOWN, LEFT or RIGHT), b.toList())
    }

    @Test
    fun boardIndexing() {
        val b = board("#L-", "7.|")
        assertEquals(4, b.index(1, 1))
        assertEquals(2, b.x(5))
        assertEquals(1, b.y(5))
        assertEquals(UP or DOWN, b[2, 1])
        assertEquals(b[5], b[2, 1])
        b[1, 1] = UP or LEFT
        assertEquals(UP or LEFT, b[4])
    }

    @Test
    fun boardCopyIsIndependent() {
        val b = board("L.")
        val c = b.copy()
        c[1] = LEFT or RIGHT
        assertEquals(BROKEN, b[1])
        assertEquals(LEFT or RIGHT, c[1])
    }

    @Test
    fun boardRejectsWrongCellCount() {
        assertFailsWith<IllegalArgumentException> { Board(2, 2, intArrayOf(0, 0, 0)) }
    }

    @Test
    fun computeTotalPrintTimeSumsWeightedCells() {
        // L@(0,0)=1*11, -@(1,0)=1001*3, #@(0,1)=0, 7@(1,1)=1002*7
        assertEquals(11L + 3003L + 7014L, computeTotalPrintTime(board("L-", "#7")))
    }

    @Test
    fun openDirectionsAllBroken() {
        val b = board("...", "...", "...")
        assertEquals(RIGHT or UP or LEFT or DOWN, openDirections(1, 1, b))
        assertEquals(RIGHT or DOWN, openDirections(0, 0, b))
        assertEquals(UP or LEFT, openDirections(2, 2, b))
    }

    @Test
    fun openDirectionsBlockedAndConnectingNeighbors() {
        assertEquals(RIGHT or DOWN, openDirections(1, 1, board(".#.", "#.-", ".|.")))
    }

    @Test
    fun openDirectionsNonConnectingNeighborsBlock() {
        assertEquals(DOWN, openDirections(1, 1, board(".-.", "|.F", "...")))
    }

    @Test
    fun openDirectionsWideBoard() {
        assertEquals(RIGHT or UP, openDirections(0, 1, board("...", "...")))
    }

    @Test
    fun openDirectionsTallBoard() {
        assertEquals(RIGHT or UP or DOWN, openDirections(0, 1, board("..", "..", "..")))
    }

    @Test
    fun connectedDirectionsNoneForBroken() {
        assertEquals(OPEN, connectedDirections(1, 1, board("...", "...", "...")))
    }

    @Test
    fun connectedDirectionsAll() {
        assertEquals(RIGHT or UP or LEFT or DOWN, connectedDirections(1, 1, board(".|.", "-.-", ".|.")))
    }

    @Test
    fun connectedDirectionsOnlyReciprocal() {
        assertEquals(UP, connectedDirections(1, 1, board(".F.", "J.L", ".-.")))
    }

    @Test
    fun connectedDirectionsTallBoard() {
        assertEquals(UP or DOWN, connectedDirections(0, 1, board("|.", "..", "|.")))
    }

    @Test
    fun deduceTraceFromTwoOpenDirections() {
        assertEquals(RIGHT or DOWN, deduceTrace(1, 1, board(".#.", "#..", "...")))
    }

    @Test
    fun deduceTraceFromConnections() {
        assertEquals(UP or LEFT, deduceTrace(1, 1, board(".|.", "-..", "...")))
    }

    @Test
    fun deduceTraceRequiresBroken() {
        assertFailsWith<IllegalArgumentException> { deduceTrace(0, 0, board("L.", "..")) }
    }

    @Test
    fun validateSolutionAcceptsLoop() {
        validateSolution(board("F7", "LJ"))
    }

    @Test
    fun validateSolutionRejectsDanglingTrace() {
        assertFailsWith<IllegalArgumentException> { validateSolution(board("F-", "LJ")) }
    }

    @Test
    fun validateSolutionRejectsBroken() {
        assertFailsWith<IllegalArgumentException> { validateSolution(board("F7", "L.")) }
    }

    @Test
    fun boardHasOneLoopSingleLoop() {
        assertTrue(boardHasOneLoop(board("F7", "LJ")))
    }

    @Test
    fun boardHasOneLoopAroundBlocked() {
        assertTrue(boardHasOneLoop(board("F-7", "|#|", "L-J")))
    }

    @Test
    fun boardHasOneLoopRejectsTwoLoops() {
        assertFalse(boardHasOneLoop(board("F7F7", "LJLJ")))
    }

    @Test
    fun boardHasOneLoopRejectsAllBlocked() {
        assertFalse(boardHasOneLoop(board("##", "##")))
    }
}
