import aoc.readCharGrid
import aoc.setup

fun solvePart1(grid: List<List<Char>>): Long {
    var numberOfSquares = 0L
    for ((top, row) in grid.withIndex()) {
        val indexes = row.withIndex().filter { it.value == '#' }.map { it.index }
        for ((i,left) in indexes.withIndex()) {
            for (j in (i + 1) until indexes.size) {
                val right = indexes[j]
                val bottom = top + right - left
                if (bottom < grid.size && grid[bottom][left] == '#' && grid[bottom][right] == '#') {
                    numberOfSquares++
                }
            }
        }
    }
    return numberOfSquares
}

fun solvePart2(grid: List<List<Char>>): Long {
    var numberOfSquares = 0L
    val width = grid[0].size
    val height = grid.size
    for (ul_y in 0 until height) {
        val width = grid[ul_y].size
        for (ul_x in 0 until grid[ul_y].size) {
            if (grid[ul_y][ul_x] == '#') {
                // naive bounds
                for (ur_y in ul_y until height) {
                    val dy = ur_y - ul_y
                    for (ur_x in (ul_x + 1) until width) {
                        if (grid[ur_y][ur_x] == '#') {
                            val dx = ur_x - ul_x
                            val bl_x = ul_x - dy
                            val bl_y = ul_y + dx
                            val br_x = ur_x - dy
                            val br_y = ur_y + dx
                            if (bl_x >= 0 && bl_y < height && br_x >= 0 && br_y < height) {
                                if (grid[bl_y][bl_x] == '#' && grid[br_y][br_x] == '#') {
                                    numberOfSquares++
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    return numberOfSquares
}

fun main(args: Array<String>) {
    val config = setup(3, args)
    val grid = readCharGrid(config.inputFile)
    val answer = if (config.part == 1) solvePart1(grid) else solvePart2(grid)
    println("Answer: $answer")
}
// ur_y < ul_x + ul_y + 1
// ur_x < grid.size + ul_x - ul_y
// ur_x >= ur_y - ul_y
// ur_y + ur_x - ul_x < grid.size