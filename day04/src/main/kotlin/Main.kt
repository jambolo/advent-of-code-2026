// Day 4

import aoc.readLines
import aoc.setup

fun everyIthCharMatches(line: String, i: Int, start: Int): Boolean {
    var color = '?'
    for (j in start until line.length step i) {
        val c = line[j]
        if (color == '?') {
            color = c
        } else if (color != c && c != '?') {
            return false
        }
    }
    return true
}

fun hasPeriod(line: String, p: Int): Boolean {
    for (start in 0 until p) {
        if (!everyIthCharMatches(line, p, start)) {
            return false
        }
    }
    return true
}

fun findSmallestPeriod(line: String): Int {
    for (p in 1 until line.length) {
        if (hasPeriod(line, p)) {
            return p
        }
    }
    return line.length
}

fun solvePart1(lines: List<String>): Long = lines.sumOf { findSmallestPeriod(it).toLong() }

fun solvePart2(lines: List<String>): Long = findSmallestPeriod(lines.joinToString("")).toLong()

fun main(args: Array<String>) {
    val config = setup(4, args)
    val lines = readLines(config.inputFile)
    val answer = if (config.part == 1) solvePart1(lines) else solvePart2(lines)
    println("Answer: $answer")
}
