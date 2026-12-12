package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Pos
import no.rodland.advent_2025.Grid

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

    override fun partTwo(): Long {
        return 0L
    }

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
