// Day 3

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
    for (ulY in 0 until height) {
        val width = grid[ulY].size
        for (ulX in grid[ulY].indices) {
            if (grid[ulY][ulX] == '#') {
                // naive bounds
                for (urY in ulY until height) {
                    val dy = urY - ulY
                    for (urX in (ulX + 1) until width) {
                        if (grid[urY][urX] == '#') {
                            val dx = urX - ulX
                            val blX = ulX - dy
                            val blY = ulY + dx
                            val brX = urX - dy
                            val brY = urY + dx
                            if (blX >= 0 && blY < height && brX >= 0 && brY < height) {
                                if (grid[blY][blX] == '#' && grid[brY][brX] == '#') {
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
