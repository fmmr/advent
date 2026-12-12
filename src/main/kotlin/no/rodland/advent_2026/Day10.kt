package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Direction
import no.rodland.advent.Pos
import no.rodland.advent_2025.Grid
import java.util.PriorityQueue

// template generated: 10/12/2026
// Fredrik Rødland 2026

class Day10(val input: List<String>) : Day<Long, Long, List<Maze>> {

    private val parsed = input.parse()

    // multiply the fewest instructions for every maze
    override fun partOne(): Long = parsed.fold(1L) { product, maze -> product * maze.fewestInstructions() }

    // in these mazes every robot can reach exactly one shelter, and every shelter exactly one robot, so each robot
    // has to go to "its" shelter, and the robots never get in each other's way: add up the distances
    private fun Maze.fewestInstructions(): Long = distances().sumOf { toShelters ->
        val reachable = toShelters.filterNotNull()
        check(reachable.size == 1) { "expected the robot to reach exactly one shelter, but it can reach ${reachable.size}" }
        reachable.single().toLong()
    }

    // broadcast mode: multiply the fewest instructions for every maze
    override fun partTwo(): Long = parsed.fold(1L) { product, maze -> product * maze.fewestBroadcasts() }

    // the mazes are separated by blank lines
    override fun List<String>.parse(): List<Maze> = joinToString("\n").trim('\n').split("\n\n").map { region ->
        val grid: Grid = region.lines().map { row -> row.toCharArray() }.toTypedArray()
        Maze(grid, grid.positionsOf('@'), grid.positionsOf('S'))
    }

    private fun Grid.positionsOf(c: Char): List<Pos> = flatMapIndexed { y, row ->
        row.indices.filter { row[it] == c }.map { x -> Pos(x, y) }
    }

    override val day = "10".toInt()
}

/** one region: the map (# is a wall, the robots @ and the shelters S stand on paths), and where the robots and shelters are */
@Suppress("ArrayInDataClass")
data class Maze(val grid: Grid, val robots: List<Pos>, val shelters: List<Pos>)

// for each robot, the number of steps to each shelter (in the order of the shelters), null if it can not get there
internal fun Maze.distances(): List<List<Int?>> = robots.map { robot ->
    val reached = grid.distancesFrom(robot)
    shelters.map { reached[it] }
}

// how many steps from start to every tile you can reach without going through a wall
private fun Grid.distancesFrom(start: Pos): Map<Pos, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val pos = queue.removeFirst()
        for (next in pos.neighbourCellsUDLR()) {
            if (next.isInGrid(this) && this[next.y][next.x] != '#' && next !in distances) {
                distances[next] = distances.getValue(pos) + 1
                queue.addLast(next)
            }
        }
    }
    return distances
}

// broadcast mode: every instruction goes to all the robots, and a robot that can not move stays where it is.
// the fewest instructions to get every robot onto its own shelter at the same time.
// a state is where all the robots are: one char per robot, the number of the tile it stands on. we search with A*:
// no robot can be done sooner than its own shortest way to its shelter, so the slowest robot tells how many
// instructions are still needed at the least.
internal fun Maze.fewestBroadcasts(): Long {
    val tiles = grid.flatMapIndexed { y, row -> row.indices.filter { row[it] != '#' }.map { x -> Pos(x, y) } }
    val numberOf = tiles.withIndex().associate { (number, pos) -> pos to number }

    // where each tile ends up for each instruction: the next tile, or the same one if there is a wall
    val moves = Direction.entries.map { direction ->
        IntArray(tiles.size) { number -> numberOf[tiles[number].next(direction)] ?: number }
    }

    // for each robot: how many steps from every tile to the robot's own shelter (the only one it can reach)
    val toShelter = distances().mapIndexed { _, toShelters ->
        val shelter = shelters[toShelters.indexOfFirst { it != null }]
        val steps = grid.distancesFrom(shelter)
        IntArray(tiles.size) { number -> steps[tiles[number]] ?: (Int.MAX_VALUE / 2) }
    }

    fun missing(state: String): Int = state.indices.maxOf { toShelter[it][state[it].code] }   // the slowest robot

    class Entry(val state: String, val steps: Int, val estimate: Int)

    val start = String(CharArray(robots.size) { numberOf.getValue(robots[it]).toChar() })
    val fewest = mutableMapOf(start to 0)
    val queue = PriorityQueue<Entry>(compareBy { it.estimate })
    queue.add(Entry(start, 0, missing(start)))
    while (queue.isNotEmpty()) {
        val (state, steps) = queue.poll().let { it.state to it.steps }
        if (steps > fewest.getValue(state)) continue
        if (missing(state) == 0) return steps.toLong()
        for (move in moves) {
            val next = String(CharArray(state.length) { move[state[it].code].toChar() })
            if (steps + 1 < (fewest[next] ?: Int.MAX_VALUE)) {
                fewest[next] = steps + 1
                queue.add(Entry(next, steps + 1, steps + 1 + missing(next)))
            }
        }
    }
    error("the robots can not all get to a shelter")
}
