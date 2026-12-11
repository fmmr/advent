package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 11/12/2026
// Fredrik Rødland 2026

class Day11(val input: List<String>) : Day<Long, Long, List<AccInstruction>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val fold = parsed.fold<AccInstruction, Long>(2026) { acc, instruction -> instruction.apply(acc) }
        return fold
    }

    // run the program backwards from 2026: every instruction can have a few possible values before it. they come in
    // runs, so keep ranges of values instead of every single value
    override fun partTwo(): Long {
        val starts = parsed.reversed().fold(listOf(2026L..2026L)) { ranges, instruction ->
            ranges.flatMap { instruction.undo(it) }.merged()
        }
        return starts.sumOf { it.last - it.first + 1 }
    }

    // "acc = acc + 48 if acc < 460", "acc = 1538 - acc"
    override fun List<String>.parse(): List<AccInstruction> = map { it.toInstruction() }

    private fun String.toInstruction(): AccInstruction {
        val operation = removePrefix("acc = ").substringBefore(" if ")
        val condition = substringAfter(" if ", "").takeIf { it.isNotEmpty() }?.toCondition()
        return if (operation.startsWith("acc + ")) {
            AccInstruction.Add(operation.removePrefix("acc + ").toLong(), condition)
        } else {
            AccInstruction.Sub(operation.removeSuffix(" - acc").toLong(), condition)
        }
    }

    // "acc < 460", "acc > -97382741377903"
    private fun String.toCondition(): AccCondition {
        val (_, comparison, limit) = split(" ")
        return when (comparison) {
            "<" -> AccCondition.Lt(limit.toLong())
            ">" -> AccCondition.Gt(limit.toLong())
            else -> error("unknown comparison: $comparison")
        }
    }

    override val day = "11".toInt()
}

/** the "if acc < 460" part of an instruction */
sealed class AccCondition {
    abstract fun holds(acc: Long): Boolean

    // all the values the condition holds for, and all the values it does not hold for
    abstract val holdsFor: LongRange
    abstract val failsFor: LongRange

    data class Lt(val limit: Long) : AccCondition() {
        override fun holds(acc: Long) = acc < limit
        override val holdsFor = Long.MIN_VALUE..<limit
        override val failsFor = limit..Long.MAX_VALUE
    }

    data class Gt(val limit: Long) : AccCondition() {
        override fun holds(acc: Long) = acc > limit
        override val holdsFor = (limit + 1)..Long.MAX_VALUE
        override val failsFor = Long.MIN_VALUE..limit
    }
}

/** one line of the input: an operation on acc, done only if the condition (when there is one) holds */
sealed class AccInstruction {
    abstract val condition: AccCondition?

    protected abstract fun operate(acc: Long): Long

    // the operation undone for a whole range: the values before, if the instruction ran
    protected abstract fun undoOperation(after: LongRange): LongRange

    fun apply(acc: Long): Long = if (condition?.holds(acc) != false) operate(acc) else acc

    // every value that could have been in acc before this instruction, if acc is somewhere in `after` now
    fun undo(after: LongRange): List<LongRange> {
        val condition = condition
        // it ran: the values before, but only those the condition holds for
        val ran = undoOperation(after).let { if (condition == null) it else it.overlap(condition.holdsFor) }
        // it was skipped: the same values, but only those the condition does not hold for
        val skipped = condition?.let { after.overlap(it.failsFor) }
        return listOfNotNull(ran, skipped)
    }

    /** acc = acc + value */
    data class Add(val value: Long, override val condition: AccCondition? = null) : AccInstruction() {
        override fun operate(acc: Long) = acc + value
        override fun undoOperation(after: LongRange) = (after.first - value)..(after.last - value)
    }

    /** acc = value - acc */
    data class Sub(val value: Long, override val condition: AccCondition? = null) : AccInstruction() {
        override fun operate(acc: Long) = value - acc
        // value - acc is its own inverse, and it turns a range around: the smallest value becomes the largest
        override fun undoOperation(after: LongRange) = (value - after.last)..(value - after.first)
    }
}

// the values in both ranges, or null if they do not meet
internal fun LongRange.overlap(other: LongRange): LongRange? {
    val first = maxOf(first, other.first)
    val last = minOf(last, other.last)
    return if (first <= last) first..last else null
}

// the same values with ranges that overlap or touch joined together: 1..3 and 4..6 become 1..6
internal fun List<LongRange>.merged(): List<LongRange> {
    val result = mutableListOf<LongRange>()
    for (range in sortedBy { it.first }) {
        val previous = result.lastOrNull()
        if (previous != null && range.first <= previous.last + 1) {
            result[result.size - 1] = previous.first..maxOf(previous.last, range.last)
        } else {
            result.add(range)
        }
    }
    return result
}
