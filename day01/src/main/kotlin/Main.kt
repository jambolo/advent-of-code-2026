// Day 1

import aoc.readLines
import aoc.setup

fun solvePart1(sorted: List<Pair<Long, Long>>): Long {
    // product of the first three numbers
    return sorted.take(3).fold(1L) { product, (key, _) -> product * key }
}

fun solvePart2(sorted: List<Pair<Long, Long>>): Long {
    // product of the last three numbers
    return sorted.takeLast(3).fold(1L) { product, (key, _) -> product * key }
}


fun main(args: Array<String>) {
    val config = setup(1, args)
    val lines = readLines(config.inputFile)
    val counts = mutableMapOf<Long, Long>()
    for (line in lines) {
        counts.merge(line.trim().toLong(), 1L, Long::plus)
    }
    val sorted = counts.toList().sortedByDescending { it.second }

    val answer = if (config.part == 1) solvePart1(sorted) else solvePart2(sorted)
    println("Answer: $answer")
}
