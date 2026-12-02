import aoc.readLines
import aoc.setup

fun solvePart1(lines: List<String>): Long = 0

fun solvePart2(lines: List<String>): Long = 0

fun main(args: Array<String>) {
    val config = setup(1, args)
    val lines = readLines(config.inputFile)
    val answer = if (config.part == 1) solvePart1(lines) else solvePart2(lines)
    println("Answer: $answer")
}
