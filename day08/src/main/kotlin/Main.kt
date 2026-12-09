// Day 8

import aoc.readLines
import aoc.setup
import java.io.File
import kotlin.math.ceil
import kotlin.math.sqrt

fun numberOfSteps(length: Long): Int {
    // The required number of steps is found like this (triangle numbers):
    return ceil((sqrt(8.0 * length + 1.0) - 1.0) * 0.5).toInt()

}

fun generatePassword(seed: String, start: Long, length: Int): String {
    // Number of steps necessary to generate enough characters
    val nSteps = numberOfSteps(start - 1L + length - seed.length)
    // The entire buffer is not needed. Only enough to generate the last step, so only 2 * N - 1 - seed.size is needed
    val nSourceSteps = numberOfSteps(2L * nSteps - 1L - seed.length)

    // Build the source buffer
    var source = StringBuilder(seed)
    for (n in 1..nSourceSteps) {
        val substring = source.substring(n - 1, 2 * n - 1)
        source.append(substring.reversed())
    }
    
    // Generate the last 2 steps needed for extracting the password
    var tail = StringBuilder()
    tail.append(source.substring((nSteps - 1) - 1, 2 * (nSteps - 1) - 1).reversed())
    tail.append(source.substring(nSteps - 1, 2 * nSteps - 1).reversed())

    val tailOffset = seed.length + (nSteps - 2) * ((nSteps - 2) + 1) / 2
    return tail.substring((start - 1 - tailOffset).toInt(), (start - 1 + length - tailOffset).toInt())
}

fun solvePart1(seed: String, start: Int, length: Int): String {
    val password = generatePassword(seed, start.toLong(), length)
    return password
}

fun solvePart2(seed: String, start: Int, length: Int): String {
    val password = generatePassword(seed, start + 100000000000000L, length)
    return password 
}

// Returns (seed, password start, password length)
fun parseInput(lines: List<String>): Triple<String, Int, Int> {
    val (seed, start, length) = lines.take(3).map { it.substringAfter(": ").trim() }
    return Triple(seed, start.toInt(), length.toInt())
}

fun main(args: Array<String>) {
    val config = setup(8, args)
    val lines = readLines(config.inputFile)
    val (seed, start, length) = parseInput(lines)
    val answer = if (config.part == 1) solvePart1(seed, start, length) else solvePart2(seed, start, length)
    println("Answer: $answer")
}
