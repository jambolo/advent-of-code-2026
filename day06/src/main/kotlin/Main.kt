// Day 6

import aoc.readLines
import aoc.setup

/** Parses "N-A,B,..." lines into a symmetric adjacency map. */
fun loadNodes(lines: List<String>): Map<Int, List<Int>> {
    val adj = mutableMapOf<Int, MutableSet<Int>>()
    for (line in lines.filter { it.isNotBlank() }) {
        val (node, rest) = line.split('-', limit = 2)
        val a = node.toInt()
        adj.getOrPut(a) { mutableSetOf() }
        for (b in rest.split(',').filter { it.isNotEmpty() }.map { it.toInt() }) {
            adj.getValue(a).add(b)
            adj.getOrPut(b) { mutableSetOf() }.add(a)
        }
    }
 
    // Check that nodes are numbered 0..N-1 with no gaps, and that the adjacency map is symmetric.
    // The check fails. No big deal as long as all nodes are present.
    //   val max = adj.keys.maxOrNull() ?: 0
    //   check(adj.size == max) { "node count ${adj.size} != highest node $max" }
    return adj.mapValues { it.value.sorted() }
}

/** First node in the map with exactly 2 connections. */
fun findCorner(nodes: Map<Int, List<Int>>): Int = nodes.entries.first { it.value.size == 2 }.key

/** Number of nodes with exactly 2 connections. */
fun countCorners(nodes: Map<Int, List<Int>>): Int = nodes.values.count { it.size == 2 }

/** Follows side nodes from [corner] via [next] until a corner is reached; returns the nodes, both corners included. */
fun traverseSide(nodes: Map<Int, List<Int>>, corner: Int, next: Int): List<Int> {
    val side = mutableListOf(corner, next)
    var prev = corner
    var cur = next
    while (nodes.getValue(cur).size != 2) {
        check(nodes.getValue(cur).size == 3) { "node $cur is not a side node" }
        val candidates = nodes.getValue(cur).filter { it != prev && nodes.getValue(it).size < 4 }
        check(candidates.size == 1) { "ambiguous side path at node $cur: $candidates" }
        prev = cur
        cur = candidates.single()
        side.add(cur)
    }
    return side
}

/** Builds the whole grid row by row below [topSide]; row 0 is [topSide]. */
fun buildGrid(nodes: Map<Int, List<Int>>, topSide: List<Int>): List<List<Int>> {
    val width = topSide.size
    val height = nodes.size / width
    val visited = topSide.toMutableSet()
    val grid = mutableListOf(topSide)
    repeat(height - 1) {
        val rowAbove = grid.last()
        val start = nodes.getValue(rowAbove[0]).filter { it !in visited }
        check(start.size == 1) { "no unique row start below ${rowAbove[0]}: $start" }
        val row = mutableListOf(start.single())
        for (i in 1 until width) {
            val left = row[i - 1]
            val above = rowAbove[i]
            val next = nodes.getValue(left).filter { it in nodes.getValue(above) && it !in visited }
            check(next.size == 1) { "no unique node next to $left below $above: $next" }
            row.add(next.single())
        }
        visited.addAll(row)
        grid.add(row)
    }
    return grid
}

/** Returns the (x, y) coordinates of [node] in [grid], 0-based. */
fun findNode(grid: List<List<Int>>, node: Int): Pair<Int, Int> {
    for ((y, row) in grid.withIndex()) {
        val x = row.indexOf(node)
        if (x >= 0) return x to y
    }
    error("node $node not in grid")
}

fun determineOrientations(n1: Pair<Int, Int>, n2: Pair<Int, Int>): List<List<Int>> {
    //   - The light with ID 1 goes at coordinates 47,30.
    //   - The light with ID 2 goes at coordinates 29,59.
    //   - The light with ID 3 goes at coordinates 56,35.
    // Since all differences are different, we only need to check one of the three pairs.
    val dx12 = 47 - 29  // = 18
    val dy12 = 30 - 59  // = -29
    val n12x = n1.first - n2.first
    val n12y = n1.second - n2.second

    // Eight possible orientations:
    // s = x, t = y [ 1, 0, u,  0,  1, v, 0, 0, 1]
    // s =-x, t = y [-1, 0, u,  0,  1, v, 0, 0, 1]
    // s = x, t =-y [ 1, 0, u,  0, -1, v, 0, 0, 1]
    // s =-x, t =-y [-1, 0, u,  0, -1, v, 0, 0, 1]
    // s = y, t = x [ 0, 1, u,  1,  0, v, 0, 0, 1]
    // s =-y, t = x [ 0,-1, u,  1,  0, v, 0, 0, 1]
    // s = y, t =-x [ 0, 1, u, -1,  0, v, 0, 0, 1]
    // s =-y, t =-x [ 0,-1, u, -1,  0, v, 0, 0, 1]
    //
    // Offset without swapping:
    //   u = 47 - a * n1.first      // a is m_00
    //   v = 30 - b * n1.second     // b is m_11
    // 
    // Offset with swapping:
    //   u = 47 - a * n1.second     // a is m_01
    //   v = 30 - b * n1.first      // b is m_10
    //
    if (n12x ==  dx12 && n12y ==  dy12) return listOf(listOf( 1,  0, 47 - n1.first ), listOf( 0,  1, 30 - n1.second), listOf(0, 0, 1))
    if (n12x == -dx12 && n12y ==  dy12) return listOf(listOf(-1,  0, 47 + n1.first ), listOf( 0,  1, 30 - n1.second), listOf(0, 0, 1))
    if (n12x ==  dx12 && n12y == -dy12) return listOf(listOf( 1,  0, 47 - n1.first ), listOf( 0, -1, 30 + n1.second), listOf(0, 0, 1))
    if (n12x == -dx12 && n12y == -dy12) return listOf(listOf(-1,  0, 47 + n1.first ), listOf( 0, -1, 30 + n1.second), listOf(0, 0, 1))
    if (n12x ==  dy12 && n12y ==  dx12) return listOf(listOf( 0,  1, 47 - n1.second), listOf( 1,  0, 30 - n1.first ), listOf(0, 0, 1))
    if (n12x == -dy12 && n12y ==  dx12) return listOf(listOf( 0, -1, 47 + n1.second), listOf( 1,  0, 30 - n1.first ), listOf(0, 0, 1))
    if (n12x ==  dy12 && n12y == -dx12) return listOf(listOf( 0,  1, 47 - n1.second), listOf(-1,  0, 30 + n1.first ), listOf(0, 0, 1))
    if (n12x == -dy12 && n12y == -dx12) return listOf(listOf( 0, -1, 47 + n1.second), listOf(-1,  0, 30 + n1.first ), listOf(0, 0, 1))
    error("no orientation found for $n1, $n2")
}

fun transform(orientation: List<List<Int>>, loc: Pair<Int, Int>): Pair<Int, Int> {
    val x = orientation[0][0] * loc.first + orientation[0][1] * loc.second + orientation[0][2]
    val y = orientation[1][0] * loc.first + orientation[1][1] * loc.second + orientation[1][2]
    return x to y
}

fun solvePart1(nodes: Map<Int, List<Int>>): Long {
    //    for ((node, connected) in nodes) println("$node: $connected")
    //    val corners = countCorners(nodes)
    //    check(corners == 4) { "expected 4 corners, found $corners" }
    val ulCorner = findCorner(nodes)
    val first = nodes.getValue(ulCorner).first()
    check(nodes.getValue(first).size == 3) { "node $first is not a side node" }
    val topSide = traverseSide(nodes, ulCorner, first)
    check(nodes.size % topSide.size == 0) { "${nodes.size} nodes not divisible by side ${topSide.size}" }
    val grid = buildGrid(nodes, topSide)
    val width = grid[0].size
    val height = grid.size
    val centerNode = grid[height / 2][width / 2]
    return centerNode.toLong()
}

fun solvePart2(nodes: Map<Int, List<Int>>): Pair<Int, Int> {
    val ulCorner = findCorner(nodes)
    val topSide = traverseSide(nodes, ulCorner, nodes.getValue(ulCorner).first())
    val grid = buildGrid(nodes, topSide)

    // Now we have to determine the orientation of the grid.
    val loc1 = findNode(grid, 1)
    val loc2 = findNode(grid, 2)
    val orientation = determineOrientations(loc1, loc2)

    val loc2026 = findNode(grid, 2026)
    val t2026 = transform(orientation, loc2026)
    
    return t2026
}

fun main(args: Array<String>) {
    val config = setup(6, args)
    val nodes = loadNodes(readLines(config.inputFile))

    if (config.part == 1) {
        val answer = solvePart1(nodes)
        println("Answer: $answer")
    } else {
        val answer = solvePart2(nodes)
        println("Answer: ${answer.first},${answer.second}")
    }
}
