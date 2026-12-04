package buri.aoc.y26.d04

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import org.junit.Test

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(16, 1)
        assertRun(8052, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(16, 2)
        assertRun(1984, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val barcodes = if (part.isOne()) {
            input
        } else {
            listOf(input.joinToString(""))
        }
        return barcodes.sumOf { getSmallestInstruction(it) }
    }

    fun getSmallestInstruction(barcode: String): Int {
        for (i in 1..barcode.length) {
            val instruction = barcode.substring(0, i)
            val chunks = barcode.chunked(instruction.length)
            var works = true
            for ((index, value) in instruction.withIndex()) {
                // Check all chunks in parallel rather than go chunk by chunk
                val colorsAtIndex = chunks.map {
                    if (index > it.lastIndex) {
                        '?'
                    } else {
                        it[index]
                    }
                }.filter { it != '?' }.toSet()
                // All chunks have ? at this spot. 
                if (colorsAtIndex.isEmpty()) {
                    continue
                }
                // Chunks are different at this spot, or the instruction value does not match.
                if (colorsAtIndex.size > 1 || value !in listOf('?', colorsAtIndex.first())) {
                    works = false
                    break
                }
            }
            if (works) {
                return instruction.length
            }
        }
        throw Exception("Couldn't find a working instruction.")
    }
}