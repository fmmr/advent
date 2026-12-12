package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Direction
import no.rodland.advent.Pos
import no.rodland.advent_2025.Grid

// template generated: 12/12/2026
// Fredrik Rødland 2026

class Day12(val input: List<String>) : Day<Long, Long, Map<Char, Room>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        return 0L
    }

    override fun partTwo(): Long {
        return 0L
    }

    // Room "T":
    // <blank line>
    // the recursive map: a grid of room names
    // <blank line>
    // the mundane map: a grid of # and .
    override fun List<String>.parse(): Map<Char, Room> {
        val room = Regex("""Room "(.)":\n\n(.*?)\n\n(.*?)(?:\n\n|\z)""", RegexOption.DOT_MATCHES_ALL)
        return room.findAll(joinToString("\n")).associate { match ->
            val (name, recursive, mundane) = match.destructured
            name.single() to Room(name.single(), recursive.toGrid(), mundane.toGrid())
        }
    }

    private fun String.toGrid(): Grid = lines().map { row -> row.toCharArray() }.toTypedArray()

    override val day = "12".toInt()
}

/** one type of room: the recursive map (room names) and the mundane map (# and .) */
data class Room(val name: Char, val recursive: Grid, val mundane: Grid)

/** a way in or out of a block: which side it is on, and how far along that side (the column for NORTH and SOUTH, the row for WEST and EAST) */
data class Door(val side: Direction, val offset: Int) {
    fun pos(size: Int): Pos = when (side) {
        Direction.NORTH -> Pos(offset, 0)
        Direction.SOUTH -> Pos(offset, size - 1)
        Direction.WEST -> Pos(0, offset)
        Direction.EAST -> Pos(size - 1, offset)
    }
}

/**
 * a block (a room, or a bigger map built from rooms) as seen from the outside: how big it is, and how many steps it
 * is between each pair of doors that are connected. the doors that are not connected to any other door are left out
 */
data class Block(val size: Int, val distances: Map<Set<Door>, Int>) {
    val doors: Set<Door> = distances.keys.flatten().toSet()

    fun distance(a: Door, b: Door): Int? = distances[setOf(a, b)]
}

// the outside of a map of # and .: its doors are the . on the edge, and the distance for each pair of doors that are connected
internal fun Grid.compact(): Block {
    val size = this.size
    val openDoors = Direction.entries.flatMap { side ->
        (0 until size).map { Door(side, it) }
    }.filter { door -> door.pos(size).let { this[it.y][it.x] } == '.' }

    val distances = mutableMapOf<Set<Door>, Int>()
    for (door in openDoors) {
        val reached = distancesFrom(door.pos(size))
        for (other in openDoors - door) {
            reached[other.pos(size)]?.let { distances[setOf(door, other)] = it }
        }
    }
    return Block(size, distances)
}

// how many steps from start to every tile you can reach on the map
private fun Grid.distancesFrom(start: Pos): Map<Pos, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val pos = queue.removeFirst()
        for (direction in Direction.entries) {
            val next = pos.next(direction)
            if (next.isInGrid(this) && this[next.y][next.x] == '.' && next !in distances) {
                distances[next] = distances.getValue(pos) + 1
                queue.addLast(next)
            }
        }
    }
    return distances
}
