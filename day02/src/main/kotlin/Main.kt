// Day 2

import aoc.readText
import aoc.setup

fun indexOf(color: Char): Int {
    // Waypoint colors are roygbv
    return when (color) {
        'r' -> 0
        'o' -> 1
        'y' -> 2
        'g' -> 3
        'b' -> 4
        'v' -> 5
        else -> throw IllegalArgumentException("Invalid color: $color")
    }
}

fun solvePart1(program: String): Long {
    var total: Long = 0
    var index0 = 0 // starting at red
    for (color in program) {
        val index1 = indexOf(color)
        total += (index1 - index0 - 1).mod(6) + 1 // maps 0 to 6
        index0 = index1
    }
    return total
}

 // Assuming all 6 colors are present. Each distance is 6, except 1 less at the 5 color switches
 fun solvePart2(program: String): Long = program.length * 6L - 5L

fun main(args: Array<String>) {
    val config = setup(2, args)
    val program = readText(config.inputFile)
    val answer = if (config.part == 1) solvePart1(program) else solvePart2(program)
    println("Answer: $answer")
}
