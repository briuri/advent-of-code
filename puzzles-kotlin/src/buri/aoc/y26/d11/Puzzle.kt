package buri.aoc.y26.d11

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(3545, 1)
        assertRun(72868401, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(40, 1)
        assertRun(164736385483806, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        if (part.isOne()) {
            return run(input, 2026L)
        }
        return reverse(input, 2026L)
    }

    fun reverse(input: List<String>, end: Long): Long {
        var ranges = mutableListOf<LongRange>()
        ranges.add(end..end)
        for (instruction in input.reversed()) {
            val tokens = instruction.split(" ")
            val newRanges = mutableListOf<LongRange>()
            for (range in ranges) {
                val newLow: Long
                val newHigh: Long
                if (instruction.contains("+")) {
                    val x = tokens[4].toLong()
                    newLow = range.first - x
                    newHigh = range.last - x
                } else {
                    val x = tokens[2].toLong()
                    newLow = x - range.last
                    newHigh = x - range.first
                }
                if (!instruction.contains("if")) {
                    newRanges.add(newLow..newHigh)
                    continue
                }

                // Handle conditional.
                val sign = tokens[7]
                val x = tokens[8].toLong()
                val lowBound = if (sign == ">") {
                    x + 1
                } else {
                    Long.MIN_VALUE
                }
                val highBound = if (sign == "<") {
                    x - 1
                } else {
                    Long.MAX_VALUE
                }                
                val boundedLow = max(newLow, lowBound)
                val boundedHigh = min(newHigh, highBound)
                if (boundedLow <= boundedHigh) {
                    newRanges.add(boundedLow..boundedHigh)
                }
                val condLow = max(range.first, x)
                val condHigh = min(range.last, x)
                if (sign == "<" && condLow <= range.last) {
                    newRanges.add(condLow..range.last)
                }
                if (sign == ">" && range.first <= condHigh) {
                    newRanges.add(range.first..condHigh)
                }
            }
            ranges = merge(newRanges)
        }
        return ranges.sumOf { it.last - it.first + 1 }
    }

    fun merge(ranges: List<LongRange>): MutableList<LongRange> {
        val sorted = ranges.sortedBy { it.first }
        val merged = mutableListOf(sorted.first())
        for (range in sorted.drop(1)) {
            val previousMerge = merged.last()
            // Last added range consumes the next one.
            if (range.first <= previousMerge.last + 1) {
                merged[merged.lastIndex] = previousMerge.first..maxOf(previousMerge.last, range.last)
            } else {
                merged.add(range)
            }
        }
        return merged
    }

    fun run(input: List<String>, start: Long): Long {
        var acc = start
        for (instruction in input) {
            val tokens = instruction.split(" ")
            if (evalCondition(tokens, acc)) {
                if (instruction.contains("+")) {
                    val x = tokens[4].toLong()
                    acc += x
                } else {
                    val x = tokens[2].toLong()
                    acc = x - acc
                }
            }
        }
        return acc
    }

    fun evalCondition(tokens: List<String>, acc: Long): Boolean {
        if (tokens.any { it == "if" }) {
            val sign = tokens[7]
            val x = tokens[8].toLong()
            return (sign == "<" && acc < x) || (sign == ">" && acc > x)
        }
        return true
    }
}