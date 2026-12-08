package no.rodland.advent

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.extension.ConditionEvaluationResult
import org.junit.jupiter.api.extension.ExecutionCondition
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import kotlin.system.measureTimeMillis
import kotlin.time.measureTimedValue

val GHA = System.getenv("RUN_FROM") == "GHA"
const val OK_TO_WAIT_PR_TEST = 600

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
    val numTestsToRun = if (GHA) 1 else test.numTests
    // the first runs are slow while the JVM warms up, so they are not timed. part of the runs, not extra ones:
    // none when there are fewer than 3 runs, otherwise a tenth of them (at least 1, at most 5)
    val numWarmUp = if (numTestsToRun < 3) 0 else (numTestsToRun / 10).coerceIn(1, 5)
    val numTimed = numTestsToRun - numWarmUp
    repeat(numWarmUp) { test.function(test.data) }
    val nanos = measureTimedValue {
        repeat(numTimed) {
            val value = test.function(test.data) to test.expected
            if (value.first != value.second) {
                println("❌ Result: ${value.first}  🎯 Expected: ${test.expected}")
                Assertions.assertEquals(test.expected, value.first)
            }
            endValue = value.first
        }
    }
    if (numTestsToRun == 1) {
        println("🎁 Result: $endValue (OK)  ⏱️ ${nanos.duration}")
    } else {
        val avg = nanos.duration / numTimed
        println("🎁 Result: $endValue (OK)")
        println("🧪 Ran $numTestsToRun ($numWarmUp warm-up, not timed), ⏱️ pr_test: $avg")
    }
    println()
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
    val numTests: Int = 1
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
    ) : this(day.padDate() + "." + description + if (live) ".LIVE" else ".TEST", function, data, expected, numTests)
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
    numTestPart1: Int = 10,
    numTestPart2: Int = 10,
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
    numTestPart1: Int = 1000,
    numTestPart2: Int = 1000,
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


