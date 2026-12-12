package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Direction
import no.rodland.advent.Pos
import no.rodland.advent_2025.Grid
import java.util.PriorityQueue

// template generated: 12/12/2026
// Fredrik Rødland 2026

class Day12(val input: List<String>) : Day<Long, Long, Map<Char, Room>> {

    private val parsed = input.parse()

    override fun partOne(): Long = shortestCrossing(parsed, expansions = 8)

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
@Suppress("ArrayInDataClass")
data class Room(val name: Char, val recursive: Grid, val mundane: Grid)

/** a way in or out of a block: which side it is on, and how far along that side (the column for NORTH and SOUTH, the row for WEST and EAST) */
data class Door(val side: Direction, val offset: Long) {
    fun pos(size: Int): Pos = when (side) {
        Direction.NORTH -> Pos(offset.toInt(), 0)
        Direction.SOUTH -> Pos(offset.toInt(), size - 1)
        Direction.WEST -> Pos(0, offset.toInt())
        Direction.EAST -> Pos(size - 1, offset.toInt())
    }
}

/**
 * a block (a room, or a bigger map built from rooms) as seen from the outside: how big it is, and how many steps it
 * is between each pair of doors that are connected. the doors that are not connected to any other door are left out
 */
data class Block(val size: Long, val distances: Map<Set<Door>, Long>) {
    val doors: Set<Door> = distances.keys.flatten().toSet()

    fun distance(a: Door, b: Door): Long? = distances[setOf(a, b)]

    // the fewest steps from a door on the left side to a door on the right side
    fun leftToRight(): Long? = distances
        .filterKeys { pair -> pair.map { it.side }.toSet() == setOf(Direction.WEST, Direction.EAST) }
        .values.minOrNull()
}

// the fewest steps from the left to the right of room T, after that many recursive expansions
internal fun shortestCrossing(rooms: Map<Char, Room>, expansions: Int): Long {
    var blocks = rooms.mapValues { (_, room) -> room.mundane.compact() }
    // each round builds every room one level bigger, out of the blocks of the level below
    repeat(expansions + 1) { blocks = rooms.mapValues { (_, room) -> expand(room, blocks) } }
    return checkNotNull(blocks.getValue('T').leftToRight()) { "no way from left to right" }
}

// the outside of a map of # and .: its doors are the . on the edge, and the distance for each pair of doors that are connected
internal fun Grid.compact(): Block {
    val size = this.size
    val openDoors = Direction.entries.flatMap { side ->
        (0 until size).map { Door(side, it.toLong()) }
    }.filter { door -> door.pos(size).let { this[it.y][it.x] } == '.' }

    val distances = mutableMapOf<Set<Door>, Long>()
    for (door in openDoors) {
        // from a tile, one step to each open tile next to it
        val reached = dijkstra(door.pos(size)) { pos ->
            Direction.entries.map { pos.next(it) }
                .filter { it.isInGrid(this) && this[it.y][it.x] == '.' }
                .map { it to 1L }
        }
        for (other in openDoors - door) {
            reached[other.pos(size)]?.let { distances[setOf(door, other)] = it }
        }
    }
    return Block(size.toLong(), distances)
}

// the recursive map of a room, with every room name replaced by that room's block from the level below.
// the new block has the doors on the edge of the whole map, and the distances between them
internal fun expand(room: Room, blocks: Map<Char, Block>): Block {
    val cells = room.recursive.map { row -> row.map { blocks.getValue(it) } }
    val n = cells.size
    val cellSize = cells[0][0].size

    // a node is a door of one of the blocks in the map
    data class Node(val pos: Pos, val door: Door)

    val edges = mutableMapOf<Node, MutableList<Pair<Node, Long>>>()
    fun connect(a: Node, b: Node, cost: Long) {
        edges.getOrPut(a) { mutableListOf() }.add(b to cost)
    }

    val onTheEdge = mutableMapOf<Node, Door>()      // the doors on the edge of the whole map, as doors of the new block
    for (y in 0 until n) {
        for (x in 0 until n) {
            val pos = Pos(x, y)
            val block = cells[y][x]
            // inside a block: from one door to another
            for ((pair, cost) in block.distances) {
                val (a, b) = pair.toList()
                connect(Node(pos, a), Node(pos, b), cost)
                connect(Node(pos, b), Node(pos, a), cost)
            }
            // between blocks: through a door to the door it meets in the next block, one step
            for (door in block.doors) {
                val next = pos.next(door.side)
                if (next.isInGrid(n, n)) {
                    val partner = Door(door.side.goBack(), door.offset)
                    if (partner in cells[next.y][next.x].doors) connect(Node(pos, door), Node(next, partner), 1)
                } else {
                    val along = if (door.side == Direction.NORTH || door.side == Direction.SOUTH) x else y
                    onTheEdge[Node(pos, door)] = Door(door.side, along * cellSize + door.offset)
                }
            }
        }
    }

    val distances = mutableMapOf<Set<Door>, Long>()
    for ((start, startDoor) in onTheEdge) {
        val reached = dijkstra(start) { edges[it].orEmpty() }
        for ((end, endDoor) in onTheEdge) {
            if (end != start) reached[end]?.let { distances[setOf(startDoor, endDoor)] = it }
        }
    }
    return Block(n * cellSize, distances)
}

// Dijkstra: the fewest steps from start to every node it can reach. `edges` gives the nodes you can go to from a node,
// each with the cost of going there
private fun <N> dijkstra(start: N, edges: (N) -> List<Pair<N, Long>>): Map<N, Long> {
    val best = mutableMapOf(start to 0L)
    val queue = PriorityQueue<Pair<N, Long>>(compareBy { it.second })
    queue.add(start to 0L)
    while (queue.isNotEmpty()) {
        val (node, distance) = queue.poll()
        if (distance > best.getValue(node)) continue
        for ((next, cost) in edges(node)) {
            val total = distance + cost
            if (total < (best[next] ?: Long.MAX_VALUE)) {
                best[next] = total
                queue.add(next to total)
            }
        }
    }
    return best
}
