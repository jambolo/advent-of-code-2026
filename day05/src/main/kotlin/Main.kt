// Day 5

import aoc.readText
import aoc.setup

enum class Operator { APPEND, MULTIPLY, DIVIDE, REPLACE, OCT, BKSP, NOP }

// replacement is only used by REPLACE ([operand->replacement])
data class Button(val operator: Operator, val a: Int? = null, val b: Int? = null)

private val buttonRegex = Regex("""\[(?:(oct)|(bksp)|([*/])?(\d+)|(\d+)->(\d+))]""")

fun parseButton(text: String): Button {
    val match = requireNotNull(buttonRegex.matchEntire(text)) { "Invalid button: $text" }
    val (oct, bksp, prefix, operand, from, to) = match.destructured
    return when {
        oct.isNotEmpty() -> Button(Operator.OCT)
        bksp.isNotEmpty() -> Button(Operator.BKSP)
        from.isNotEmpty() -> Button(Operator.REPLACE, from.toInt(), to.toInt())
        prefix == "*" -> Button(Operator.MULTIPLY, operand.toInt())
        prefix == "/" -> Button(Operator.DIVIDE, operand.toInt())
        else -> Button(Operator.APPEND, operand.toInt())
    }
}

fun parseButtons(line: String): List<Button> = line.trim().split(Regex("""\s+""")).map(::parseButton) + Button(Operator.NOP)

fun executeButton(button: Button, value: Long): Long {
    return when (button.operator) {
        Operator.APPEND -> value * 10 + button.a!!
        Operator.MULTIPLY -> value * button.a!!
        Operator.DIVIDE -> value / button.a!!
        Operator.REPLACE -> value.toString().replace(button.a!!.toString(), button.b!!.toString()).toLong()
        Operator.OCT -> value.toString(8).toLong()
        Operator.BKSP -> value / 10
        Operator.NOP -> value
    }
}

fun executeSequence(buttons: List<Button>, initialValue: Long = 0): Long {
    return buttons.fold(initialValue) { acc, button -> executeButton(button, acc) }
}

fun solvePart1(line: String): Long {
    val buttons = parseButtons(line)
    // every ordered sequence of 3 presses, repeats allowed
    val combinations = buttons.flatMap { a -> buttons.flatMap { b -> buttons.map { c -> listOf(a, b, c) } } }
    val values = combinations.map(::executeSequence).toSet()
    return values.sum()
}

fun solvePart2(line: String): Long {
    val buttons = parseButtons(line)
    val values = mutableSetOf<Long>(0L)
    var oldSize: Int
    do {
        oldSize = values.size
        val newValues =
            values
                .flatMap { value -> buttons.map { button -> executeButton(button, value) } }
                .filter { it <= 9999 }
        values.addAll(newValues)
    } while (values.size != oldSize)
    return values.sum()
}

fun main(args: Array<String>) {
    val config = setup(5, args)
    val line = readText(config.inputFile)
    val answer = if (config.part == 1) solvePart1(line) else solvePart2(line)
    println("Answer: $answer")
}
