package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Direction
import no.rodland.advent.Pos
import no.rodland.advent.copy
import no.rodland.advent_2025.Grid

// template generated: 09/12/2026
// Fredrik Rødland 2026

// microseconds to print a tile, before it is multiplied by the position factor of the tile
private val PRINT_TIME = mapOf(
    '|' to 2L,
    '-' to 3L,
    'F' to 5L,
    '7' to 7L,
    'L' to 11L,
    'J' to 13L,
    '.' to 0L,
    '#' to 0L,
)

// the directions a tile can connect in. a dot may connect anywhere, a # nowhere
private val CONNECTS = mapOf(
    '|' to setOf(Direction.NORTH, Direction.SOUTH),
    '-' to setOf(Direction.WEST, Direction.EAST),
    'F' to setOf(Direction.SOUTH, Direction.EAST),
    '7' to setOf(Direction.SOUTH, Direction.WEST),
    'L' to setOf(Direction.NORTH, Direction.EAST),
    'J' to setOf(Direction.NORTH, Direction.WEST),
    '.' to Direction.entries.toSet(),
    '#' to emptySet(),
)

// the opposite of CONNECTS: which trace connects in these two directions (only the traces connect in exactly two)
private val SHAPE_FOR = CONNECTS
    .filterValues { it.size == 2 }
    .entries.associate { (shape, directions) -> directions to shape }

// a neighbor of a dot: a trace pointing at it (LINK), another dot that might connect to it (DOT), or nothing (BLOCKED)
private enum class Neighbor { LINK, DOT, BLOCKED }

// position factor of a tile = START_FACTOR + (tiles from the top edge) * ROW_FACTOR + (tiles from the left edge) * COLUMN_FACTOR
private const val START_FACTOR = 1L
private const val ROW_FACTOR = 1L
private const val COLUMN_FACTOR = 1000L

class Day09(val input: List<String>) : Day<Long, Long, Grid> {

    private val grid = input.parse()

    override fun partOne(): Long {
        val deduced = grid.deduce()
        return deduced.calculatePrintTime()
    }

    private fun Grid.calculatePrintTime(): Long {
        return this.flatMapIndexed { y, chars ->
            chars.mapIndexed { x, ch ->
                val printTime = PRINT_TIME.getValue(ch)
                val positionFactor = START_FACTOR + y * ROW_FACTOR + x * COLUMN_FACTOR
                printTime * positionFactor
            }
        }.sum()
    }

    // settle every dot we can tell the shape of, and repeat: each settled dot can make its neighbors settable.
    // works on a copy, so the parsed grid is the same for every run
    private fun Grid.deduce(): Grid {
        val deduced = this.copy()
        var settables = deduced.findSettable()
        while (settables.isNotEmpty()) {
            // work out all the new values before writing any of them, so they are all based on the same grid
            settables.associateWith { deduced.getNewValue(it) }
                .forEach { (pos, shape) -> deduced[pos.y][pos.x] = shape }
            settables = deduced.findSettable()
        }
        return deduced
    }

    private fun Grid.findSettable(): Set<Pos> = flatMapIndexed { y, chars ->
        chars.indices.map { x -> Pos(x, y) }
    }.filter { isSettable(it) }.toSet()

    private fun Grid.isSettable(pos: Pos): Boolean = this[pos.y][pos.x] == '.' && connections(pos) != null

    private fun Grid.getNewValue(pos: Pos): Char {
        val directions = checkNotNull(connections(pos)) { "$pos is not settable" }
        return SHAPE_FOR.getValue(directions)
    }

    // the two directions a dot must connect in, if we can tell yet (null if not):
    // - two traces already point at it, whatever else is around it, or
    // - exactly two of its neighbors could connect to it (another dot counts, it may connect later)
    private fun Grid.connections(pos: Pos): Set<Direction>? {
        val neighborKinds = neighbors(pos)
        val links = neighborKinds.filterValues { it == Neighbor.LINK }.keys
        val possible = neighborKinds.filterValues { it != Neighbor.BLOCKED }.keys
        return when {
            links.size == 2 -> links
            possible.size == 2 -> possible
            else -> null
        }
    }

    // what each of the four neighbors of pos is, seen from pos
    private fun Grid.neighbors(pos: Pos): Map<Direction, Neighbor> = Direction.entries.associateWith { d ->
        val neighbor = pos.next(d)
        if (!neighbor.isInGrid(this)) {
            Neighbor.BLOCKED
        } else {
            val ch = this[neighbor.y][neighbor.x]
            when {
                ch == '.' -> Neighbor.DOT
                d.goBack() in CONNECTS.getValue(ch) -> Neighbor.LINK
                else -> Neighbor.BLOCKED
            }
        }
    }

    override fun partTwo(): Long {
        val deduced = grid.deduce()
        var unresolved = deduced.groups().map { it.toList() }
        // settle every group that has just one filling that works, and go round again: each settled group can
        // rule out fillings in the others
        while (unresolved.isNotEmpty()) {
            val stillOpen = mutableListOf<List<Pos>>()
            for (group in unresolved) {
                val valid = deduced.fillings(group)
                check(valid.isNotEmpty()) { "no filling works for the group at ${group.first()}" }
                if (valid.size == 1) deduced.set(group.zip(valid.single()).toMap()) else stillOpen.add(group)
            }
            check(stillOpen.size < unresolved.size) { "stuck: no group has just one filling that works" }
            unresolved = stillOpen
        }
        return deduced.calculatePrintTime()
    }

    private fun Grid.countDots(): Int = sumOf { row -> row.count { it == '.' } }

    private fun Grid.set(index: Map<Pos, Char>) {
        index.forEach { (pos, ch) -> this[pos.y][pos.x] = ch }
    }

    // all the ways to fill the dots of one group so that every tile agrees with its neighbors, one list of shapes per
    // filling, in the order of the group. internal, so the test can call it.
    // a shape that closes a loop is dropped at once, since that loop can't take in the dots still left: the one
    // exception is the very last dot of the last group, which has to close the one loop through every trace
    internal fun Grid.fillings(group: List<Pos>): List<List<Char>> {
        val work = this.copy()                         // never touch the real board
        val result = mutableListOf<List<Char>>()
        val lastGroup = countDots() == group.size
        val traces = sumOf { row -> row.count { it in SHAPE_FOR.values } } + group.size

        fun fill(index: Int) {
            if (index == group.size) {                 // every dot has a shape: that is one filling
                result.add(group.map { work[it.y][it.x] })
                return
            }
            val pos = group[index]
            for (shape in work.candidates(pos)) {
                work[pos.y][pos.x] = shape             // try this shape...
                val loop = work.loopLength(pos)        // only the tile we just placed can close a loop
                val lastDot = lastGroup && index == group.size - 1
                if (loop == null || (lastDot && loop == traces)) {
                    fill(index + 1)                    // ...and see how far the rest gets
                }
            }
            work[pos.y][pos.x] = '.'                   // back up: leave the dot empty again
        }

        fill(0)
        return result
    }

    // walk from the trace at start, leaving the way it connects.
    // returns the number of tiles in the loop if we are back at start, null if the line ends before that
    private fun Grid.loopLength(start: Pos): Int? {
        var pos = start
        var direction = CONNECTS.getValue(this[start.y][start.x]).first()
        var length = 0
        do {
            length++
            pos = pos.next(direction)
            // two directions = a trace. a dot, a # or the edge ends the walk
            val connects = getOrNull(pos.y)?.getOrNull(pos.x)?.let { CONNECTS[it] }?.takeIf { it.size == 2 }
            if (connects == null || direction.goBack() !in connects) return null
            direction = (connects - direction.goBack()).single()   // leave the way we did not come from
        } while (pos != start)
        return length
    }

    // the shapes the dot at pos could be, given what is around it now. internal, so the test can call it
    internal fun Grid.candidates(pos: Pos): List<Char> {
        val neighborKinds = neighbors(pos)
        val links = neighborKinds.filterValues { it == Neighbor.LINK }.keys
        val possible = neighborKinds.filterValues { it != Neighbor.BLOCKED }.keys
        return SHAPE_FOR
            .filterKeys { directions -> directions.containsAll(links) && possible.containsAll(directions) }
            .values.toList()
    }
    private fun Grid.groups():  List<Set<Pos>> {
        val visited = mutableSetOf<Pos>()
        val groups = mutableListOf<Set<Pos>>()
        for (y in this.indices) {
            for (x in this[y].indices) {
                val pos = Pos(x, y)
                if (this[y][x] == '.' && pos !in visited) {
                    val group = mutableSetOf<Pos>()
                    group += exploreGroup(pos).also { visited += it }
                    groups.add(group)
                }
            }
        }
        return groups
    }

    private fun Grid.exploreGroup(pos: Pos):  Set<Pos>{
        val group = mutableSetOf<Pos>()
        val stack = ArrayDeque<Pos>()
        stack.add(pos)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            if (current !in group) {
                group.add(current)
                val neighbors = Direction.entries.map { current.next(it) }.filter { it.isInGrid(this) && this[it.y][it.x] == '.' }
                stack.addAll(neighbors)
            }
        }
        return group
    }


    override fun List<String>.parse(): Grid {
        return map { row -> row.toCharArray() }.toTypedArray()
    }

    override val day = "09".toInt()
}

