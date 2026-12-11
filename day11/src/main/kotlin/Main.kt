// Day 11

import aoc.readLines
import aoc.setup

enum class Comparison { LESS, GREATER }

data class Condition(val comparison: Comparison, val value: Long)

sealed interface Operation {
    val n: Long
    // acc = acc + n
    data class Add(override val n: Long) : Operation
    // acc = n - acc
    data class InverseAdd(override val n: Long) : Operation
}

data class Instruction(val operation: Operation, val condition: Condition?)

typealias Program = List<Instruction>

fun parseInstruction(line: String): Instruction {
    val tokens = line.trim().split(Regex("\\s+"))
    require(tokens.size == 5 || tokens.size == 9) { "Bad instruction: $line" }
    require(tokens[0] == "acc" && tokens[1] == "=") { "Bad instruction: $line" }

    val operation = when {
        tokens[2] == "acc" && tokens[3] == "+" -> Operation.Add(tokens[4].toLong())
        tokens[3] == "-" && tokens[4] == "acc" -> Operation.InverseAdd(tokens[2].toLong())
        else -> throw IllegalArgumentException("Bad operation: $line")
    }

    val condition = if (tokens.size == 9) {
        require(tokens[5] == "if" && tokens[6] == "acc") { "Bad condition: $line" }
        val comparison = when (tokens[7]) {
            "<" -> Comparison.LESS
            ">" -> Comparison.GREATER
            else -> throw IllegalArgumentException("Bad comparison: $line")
        }
        Condition(comparison, tokens[8].toLong())
    } else
        null

    return Instruction(operation, condition)
}

fun parseProgram(lines: List<String>): Program =
     lines.filter { it.isNotBlank() }.map(::parseInstruction)

fun execute(program: Program, initial: Long): Long =
    program.fold(initial) { acc, instruction ->
        val cond = instruction.condition
        if (cond == null ||
            cond.comparison == Comparison.LESS && acc < cond.value ||
            cond.comparison == Comparison.GREATER && acc > cond.value)
            when (val op = instruction.operation) {
                is Operation.Add -> acc + op.n
                is Operation.InverseAdd -> op.n - acc
            }
        else
            acc 
    }

fun solvePart1(program: Program): Long {
    return execute(program, 2026L)
}

fun intersect(a: LongRange, b: LongRange): LongRange? =
    (maxOf(a.first, b.first)..minOf(a.last, b.last)).takeUnless { it.isEmpty() }

fun merge(ranges: List<LongRange>): List<LongRange> =
    ranges.sortedBy { it.first }.fold(mutableListOf()) { out, r ->
        val last = out.lastOrNull()
        if (last != null && r.first <= last.last + 1) out[out.lastIndex] = last.first..maxOf(last.last, r.last)
        else out.add(r)
        out
    }

// Ranges of inputs to the instruction that produce a value in r
fun preimage(r: LongRange, instruction: Instruction): List<LongRange> {
    val all = Long.MIN_VALUE..Long.MAX_VALUE
    val (runs, skips) = when (val c = instruction.condition) {
        null -> all to LongRange.EMPTY
        else -> when (c.comparison) {
            Comparison.LESS -> Long.MIN_VALUE..(c.value - 1) to c.value..Long.MAX_VALUE
            Comparison.GREATER -> (c.value + 1)..Long.MAX_VALUE to Long.MIN_VALUE..c.value
        }
    }
    val ran = when (val op = instruction.operation) {
        is Operation.Add -> (r.first - op.n)..(r.last - op.n)
        is Operation.InverseAdd -> (op.n - r.last)..(op.n - r.first)
    }
    return listOfNotNull(intersect(ran, runs), intersect(r, skips))
}

// Ranges of initial values that produce 2026
fun preimages(program: Program): List<LongRange> =
    program.asReversed().fold(listOf(2026L..2026L)) { acc, instruction ->
        merge(acc.flatMap { preimage(it, instruction) })
    }

fun solvePart2(program: Program): Long =
    preimages(program).sumOf { it.last - it.first + 1 }

fun main(args: Array<String>) {
    val config = setup(11, args)
    val program = parseProgram(readLines(config.inputFile))

    val answer = if (config.part == 1) solvePart1(program) else solvePart2(program)
    println("Answer: $answer")
}
