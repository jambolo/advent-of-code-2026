package aoc

import java.io.File
import kotlin.system.exitProcess

data class Setup(val day: Int, val part: Int, val inputFile: String)

/** Parses `--part <1|2>` and `--example`, and prints the banner. */
fun setup(day: Int, args: Array<String>): Setup {
    var part = 1
    var inputFile = "input.txt"
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--part" -> part = args.getOrNull(++i)?.toIntOrNull()?.takeIf { it in 1..2 } ?: usage()
            "--example" -> inputFile = "example.txt"
            else -> usage()
        }
        i++
    }
    println("=== Day $day, part $part ===")
    return Setup(day, part, inputFile)
}

private fun usage(): Nothing {
    System.err.println("usage: [--part <1|2>] [--example]")
    exitProcess(2)
}

/** Whole file without trailing newlines. */
fun readText(path: String): String = File(path).readText().trimEnd('\n', '\r')

fun readLines(path: String): List<String> = File(path).readLines()

/** Comma-separated integers. */
fun readInts(path: String): List<Int> =
    readText(path).split(',', '\n').filter { it.isNotBlank() }.map { it.trim().toInt() }

fun readCharGrid(path: String): List<List<Char>> = readLines(path).map { it.toList() }

/** One digit per cell. */
fun readIntGrid(path: String): List<List<Int>> = readLines(path).map { line -> line.map { it.digitToInt() } }
