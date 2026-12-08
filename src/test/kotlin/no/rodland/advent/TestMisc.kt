package no.rodland.advent

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.extension.ConditionEvaluationResult
import org.junit.jupiter.api.extension.ExecutionCondition
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import kotlin.system.measureTimeMillis
import kotlin.time.Duration
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

val GHA = System.getenv("RUN_FROM") == "GHA"
const val OK_TO_WAIT_PR_TEST = 600

// numTests = AUTO (the default): pick the number of runs from how long a run takes. a test gets about
// WARM_UP_MILLIS of warm-up and then about MEASURE_MILLIS of timed runs, but never more than MAX_RUNS of either, so
// fast tests are done in a few ms. the whole test (warm-up and timed runs) is kept within BUDGET_MILLIS. a test whose
// first run is slower than SLOW_RUN_MILLIS is not repeated: that one run is reported as the time.
// give numTests a number to override it.
const val AUTO = -1
const val WARM_UP_MILLIS = 30L
const val MEASURE_MILLIS = 70L
const val BUDGET_MILLIS = 200L
const val MAX_RUNS = 1000
const val MIN_RUNS = 3              // timed runs for a test that is not slow, if they fit in the budget
const val SLOW_RUN_MILLIS = 100L    // a run slower than this is a slow test: two runs would not fit in BUDGET_MILLIS

fun <T> report(function: () -> Pair<T, T>) {
    getHeader().run {
        printHeader(this)
    }
    val millis = measureTimeMillis {
        val value = function()
        // Always-on simple Christmas emojis
        println("✅ Result: ${value.first}  🎯 Expected: ${value.second}")
        Assertions.assertEquals(value.second, value.first)
    }
    println("⏱️ took: ${millis}ms")
    println()
}

fun <T, U> report(test: AOCTest<T, U>) {
    test.name.run {
        printHeader(this)
    }
    var endValue: U? = null
    val auto = test.numTests == AUTO
    // the JVM needs a lot of runs to get fast (the very first run is by far the slowest), so warm up before timing.
    // only when the test is repeated, and on top of the timed runs
    val repeated = !GHA && (auto || test.numTests >= 3)
    fun runOnce() {
        val value = test.function(test.data) to test.expected
        if (value.first != value.second) {
            println("❌ Result: ${value.first}  🎯 Expected: ${test.expected}")
            Assertions.assertEquals(test.expected, value.first)
        }
        endValue = value.first
    }
    // warm up with the same code as the timed runs, so the checking of the result is warmed up too
    val warmUp = measureTimedValue { if (repeated && test.warmUp) warmUp { runOnce() } else 0 }
    // a slow test is done after its one warm-up run: that run is the measurement (a second run would only double the wait)
    if (auto && warmUp.value == 1 && warmUp.duration.inWholeMilliseconds > SLOW_RUN_MILLIS) {
        println("🎁 Result: $endValue (OK)  ⏱️ ${warmUp.duration} (auto, one run: too slow to repeat)")
        println()
        return
    }
    val timed = measureTimedValue {
        // the first timed run tells how long a (warmed up) run takes, which decides how many more to do
        val first = measureTime { runOnce() }
        val numTestsToRun = when {
            GHA -> 1
            !auto -> test.numTests
            warmUp.value == 0 -> MAX_RUNS
            else -> autoRuns(first, warmUp.duration)
        }
        repeat(numTestsToRun - 1) { runOnce() }
        numTestsToRun
    }
    val numTestsToRun = timed.value
    val nanos = timed
    // what was done before the timed runs, and why the number of runs is what it is
    val notes = listOfNotNull(
        if (auto && !GHA) "auto" else null,
        if (warmUp.value > 0) "after ${warmUp.value} warm-up runs, ${warmUp.duration}" else null,
    ).joinToString(", ").let { if (it.isEmpty()) "" else " ($it)" }
    if (numTestsToRun == 1) {
        println("🎁 Result: $endValue (OK)  ⏱️ ${nanos.duration}$notes")
    } else {
        val avg = nanos.duration / numTestsToRun
        println("🎁 Result: $endValue (OK)")
        println("🧪 Ran $numTestsToRun$notes, ⏱️ pr_test: $avg")
    }
    println()
}

// run the test (not timed) for up to WARM_UP_MILLIS or MAX_RUNS runs, whichever comes first, and return the number of
// runs. a test that is slower than the budget gets just one warm-up run
private fun warmUp(run: () -> Unit): Int {
    val stopAt = System.nanoTime() + WARM_UP_MILLIS * 1_000_000
    var runs = 0
    while (runs < MAX_RUNS && System.nanoTime() < stopAt) {
        run()
        runs++
    }
    return runs
}

// how many timed runs in total (the first one, which took [first], is one of them): as many as fit in MEASURE_MILLIS,
// but at least MIN_RUNS unless the test is slow, and in any case only as many as fit in BUDGET_MILLIS for the whole test
private fun autoRuns(first: Duration, warmUp: Duration): Int {
    val nanos = first.inWholeNanoseconds.coerceAtLeast(1)
    val wanted = maxOf(MEASURE_MILLIS * 1_000_000 / nanos, if (nanos < SLOW_RUN_MILLIS * 1_000_000) MIN_RUNS.toLong() else 1L)
    val fitting = (BUDGET_MILLIS * 1_000_000 - warmUp.inWholeNanoseconds - nanos) / nanos + 1
    return wanted.coerceAtMost(fitting).coerceIn(1L, MAX_RUNS.toLong()).toInt()
}


private fun getHeader(): String {
    val method = Thread.currentThread().stackTrace[3].methodName
    val name = method.split(",")
    return if (name.size == 4) {
        "DAY: ${name[0]}, PART: ${name[1]}, DATA: ${name[2]}, TAKE: ${name[3]}"
    } else {
        "DAY: ${name[0]}, PART: ${name[1]}, DATA: ${name[2]}"
    }
}

private fun printHeader(title: String) = println("🎄 $title 🎄")

class DisableSlowCond : ExecutionCondition {
    override fun evaluateExecutionCondition(context: ExtensionContext): ConditionEvaluationResult {
        val isSlow = context.element.get().getAnnotation(Slow::class.java)
        return if (isSlow != null && isSlow.approximateRunTimeInMillis > OK_TO_WAIT_PR_TEST) {
            ConditionEvaluationResult.disabled("Disabled ${context.displayName}. Marked as slow: ${isSlow.approximateRunTimeInMillis} ms > $OK_TO_WAIT_PR_TEST ms")
        } else {
            ConditionEvaluationResult.enabled("Enabled")
        }
    }
}

//@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
@Retention
@ExtendWith(DisableSlowCond::class)
annotation class DisableSlow

@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
@Retention
annotation class Slow(val approximateRunTimeInMillis: Int)

data class AOCTest<I, T>(
    val name: String,
    val function: (I) -> T,
    val data: I,
    val expected: T,
    val numTests: Int = 1,
    // the init tests are there to warm things up and to time the setup, so they are not warmed up themselves
    val warmUp: Boolean = true,
) {
    constructor(
        function: (I) -> T,
        data: I,
        expected: T,
        numTests: Int,
        day: Int,
        part: Part,
        live: Boolean,
        description: String = part.toString()
    ) : this(day.padDate() + "." + description + if (live) ".LIVE" else ".TEST", function, data, expected, numTests, warmUp = part != Part.INIT)
}

fun Int.padDate(): String = if (this < 10) "0$this" else this.toString()

enum class Part { ONE, TWO, INIT }

class AOCTestSuite<I, T, S>(
    val livePart1: AOCTest<T, I>,
    val livePart2: AOCTest<S, I>,
    val testPart1: AOCTest<T, I>,
    val testPart2: AOCTest<S, I>,
    val initLive: AOCTest<*, *>,
    val initTest: AOCTest<*, *>,
)

fun <T, S, U> defaultTestSuiteParseOnCall(
    day: Int,
    part1: (U) -> T,
    part2: (U) -> S,
    liveData: U,
    testData: U,
    testPart1: T,
    livePart1: T,
    testPart2: S,
    livePart2: S,
    numTestPart1: Int = AUTO,
    numTestPart2: Int = AUTO,
) = AOCTestSuite(
    AOCTest(part1, liveData, livePart1, numTestPart1, day = day, part = Part.ONE, live = true),
    AOCTest(part2, liveData, livePart2, numTestPart2, day = day, part = Part.TWO, live = true),
    AOCTest(part1, testData, testPart1, 1, day, part = Part.ONE, live = false),
    AOCTest(part2, testData, testPart2, 1, day, part = Part.TWO, live = false),
    AOCTest(part1, liveData, livePart1, 1, day = day, part = Part.ONE, live = true),
    AOCTest(part2, liveData, livePart2, 1, day = day, part = Part.TWO, live = true),
)


fun <T, S> defaultTestSuiteParseOnInit(
    liveDay: Day<T, S, *>,
    testDay: Day<T, S, *>,
    testPart1: T,
    livePart1: T,
    testPart2: S,
    livePart2: S,
    initLive: () -> Unit = {},
    initTest: () -> Unit = {},
    numTestPart1: Int = AUTO,
    numTestPart2: Int = AUTO,
    numInitLive: Int = 100,
    numInitTest: Int = 100,
) = AOCTestSuite(
    AOCTest({ liveDay.partOne() }, Unit, livePart1, numTestPart1, liveDay.day, Part.ONE, true),
    AOCTest({ liveDay.partTwo() }, Unit, livePart2, numTestPart2, liveDay.day, Part.TWO, true),
    AOCTest({ testDay.partOne() }, Unit, testPart1, 1, liveDay.day, Part.ONE, false),
    AOCTest({ testDay.partTwo() }, Unit, testPart2, 1, liveDay.day, Part.TWO, false),
    AOCTest({ initLive() }, Unit, Unit, numInitLive, liveDay.day, Part.INIT, live = true),
    AOCTest({ initTest() }, Unit, Unit, numInitTest, liveDay.day, Part.INIT, live = false),
)


