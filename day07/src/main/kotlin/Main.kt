// Day 7

import aoc.readLines
import aoc.setup
import java.math.BigInteger

sealed interface NodeRelation {
    data class At(val x: Int, val y: Int) : NodeRelation
    data class From(val nodeOther: String, val dx: Int, val dy: Int) : NodeRelation
    data class Between(val nodeA: String, val nodeB: String) : NodeRelation
}

typealias RelationMap = Map<String, List<NodeRelation>>

private val atRegex = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
private val fromRegex = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
private val betweenRegex = Regex("""(\w+) is between (\w+) and (\w+)""")

// Parses a relation line into (node name, relation)
fun parseRelation(line: String): Pair<String, NodeRelation> {
    atRegex.matchEntire(line)?.destructured?.let { (n, x, y) ->
        return n to NodeRelation.At(x.toInt(), y.toInt())
    }
    fromRegex.matchEntire(line)?.destructured?.let { (n, dx, dy, a) ->
        return n to NodeRelation.From(a, dx.toInt(), dy.toInt())
    }
    betweenRegex.matchEntire(line)?.destructured?.let { (n, a, b) ->
        return n to NodeRelation.Between(a, b)
    }
    error("Invalid relation: $line")
}

fun parseLines(lines: List<String>): RelationMap {
    return lines.map { parseRelation(it) }
        .groupBy({ it.first }, { it.second })
}

fun locate(map: RelationMap, node: String, visited: Set<String> = emptySet()): Pair<Int, Int>? {
    if (node in visited) return null
    val path = visited + node
    val relations = map[node] ?: return null
    // Find the location of the node recursively
    return relations.firstNotNullOfOrNull { relation ->
        when (relation) {
            is NodeRelation.At -> relation.x to relation.y
            is NodeRelation.From -> {
                val baseLocation = locate(map, relation.nodeOther, path) ?: return@firstNotNullOfOrNull null
                baseLocation.first + relation.dx to baseLocation.second + relation.dy
            }
            is NodeRelation.Between -> {
                val locA = locate(map, relation.nodeA, path) ?: return@firstNotNullOfOrNull null
                val locB = locate(map, relation.nodeB, path) ?: return@firstNotNullOfOrNull null
                (locA.first + locB.first) / 2 to (locA.second + locB.second) / 2
            }
        }
    }
}

// Exact rational number in lowest terms with a positive denominator
class Frac private constructor(val num: BigInteger, val den: BigInteger) {
    operator fun plus(o: Frac) = of(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Frac) = of(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Frac) = of(num * o.num, den * o.den)
    operator fun div(o: Frac) = of(num * o.den, den * o.num)
    val isZero get() = num.signum() == 0
    override fun toString() = if (den == BigInteger.ONE) "$num" else "$num/$den"

    companion object {
        val ZERO = of(0)
        fun of(n: Int) = Frac(n.toBigInteger(), BigInteger.ONE)
        fun of(n: BigInteger, d: BigInteger): Frac {
            val g = n.gcd(d).let { if (d.signum() < 0) -it else it }
            return Frac(n / g, d / g)
        }
    }
}

// Linear equation: sum(coeffs[node] * node) = (x, y)
class Row(val coeffs: MutableMap<String, Frac>, var x: Frac, var y: Frac) {
    // Subtracts factor * other from this row
    fun eliminate(other: Row, factor: Frac) {
        for ((node, c) in other.coeffs) {
            val v = (coeffs[node] ?: Frac.ZERO) - factor * c
            if (v.isZero) coeffs.remove(node) else coeffs[node] = v
        }
        x -= factor * other.x
        y -= factor * other.y
    }

    fun scale(divisor: Frac) {
        coeffs.replaceAll { _, c -> c / divisor }
        x /= divisor
        y /= divisor
    }
}

// One equation per relation
fun toRows(map: RelationMap): List<Row> {
    return map.flatMap { (node, relations) ->
        relations.map { relation ->
            when (relation) {
                is NodeRelation.At ->
                    Row(mutableMapOf(node to Frac.of(1)), Frac.of(relation.x), Frac.of(relation.y))
                is NodeRelation.From ->
                    Row(
                        mutableMapOf(node to Frac.of(1), relation.nodeOther to Frac.of(-1)),
                        Frac.of(relation.dx),
                        Frac.of(relation.dy),
                    )
                is NodeRelation.Between ->
                    Row(
                        mutableMapOf(node to Frac.of(2), relation.nodeA to Frac.of(-1), relation.nodeB to Frac.of(-1)),
                        Frac.ZERO,
                        Frac.ZERO,
                    )
            }
        }
    }
}

// Reduces the rows to reduced row echelon form, keyed by pivot node
fun gaussJordan(rows: List<Row>): Map<String, Row> {
    val pivots = mutableMapOf<String, Row>()
    for (row in rows) {
        for (node in row.coeffs.keys.toList()) {
            val pivot = pivots[node] ?: continue
            row.eliminate(pivot, row.coeffs.getValue(node))
        }
        if (row.coeffs.isEmpty()) {
            check(row.x.isZero && row.y.isZero) { "Inconsistent relations" }
            continue
        }
        val (node, coeff) = row.coeffs.entries.first().toPair()
        row.scale(coeff)
        for (pivot in pivots.values) {
            pivot.coeffs[node]?.let { pivot.eliminate(row, it) }
        }
        pivots[node] = row
    }
    return pivots
}

fun solvePart1(map: RelationMap): String {
    val (x, y) = locate(map, "SHOVEL") ?: error("Shovel not found")
    return "$x,$y"
}

fun solvePart2(map: RelationMap): String {
    val row = gaussJordan(toRows(map))["X"]?.takeIf { it.coeffs.size == 1 } ?: error("X not found")
    return "${row.x},${row.y}"
}


fun main(args: Array<String>) {
    val config = setup(7, args)
    val lines = readLines(config.inputFile)
    val map = parseLines(lines)
    val answer = if (config.part == 1) solvePart1(map) else solvePart2(map)
    println("Answer: $answer")
}
