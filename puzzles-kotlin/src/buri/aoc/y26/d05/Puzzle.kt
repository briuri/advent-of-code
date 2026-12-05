package buri.aoc.y26.d05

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
        assertRun(4268, 1)
        assertRun(21813, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(35332647, 1)
        assertRun(41811222, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val buttons = input[0].split(" ").map { it.drop(1).dropLast(1) }

        val reached = mutableSetOf("0")
        var frontier = mutableListOf("0")
        var i = 0
        while (true) {
            val nextFrontier = mutableSetOf<String>()
            while (frontier.isNotEmpty()) {
                val display = frontier.removeFirst()
                for (button in buttons) {
                    val result = push(part, button, display)
                    nextFrontier.add(result)
                }
            }
            
            // Only push 3 buttons in part 1.
            if (part.isOne() && i == 3) {
                break
            }
            // Stop pushing buttons when no new display values appear.
            if (part.isTwo() && (nextFrontier - reached).isEmpty()) {
                break
            }
            reached.addAll(nextFrontier)
            frontier = nextFrontier.toMutableList()
            i++
        }
        return reached.sumOf { it.toLong() }
    }

    fun push(part: Part, button: String, display: String): String {
        val nextDisplay =
            if (button.toLongOrNull() != null) {
                if (display == "0") {
                    button
                } else {
                    "$display$button"
                }
            } else if (button[0] == '*') {
                (display.toLong() * button.drop(1).toLong()).toString()
            } else if (button[0] == '/') {
                (display.toLong() / button.drop(1).toLong()).toString()
            } else if (button.contains("->")) {
                val tokens = button.split("->")
                (display.replace(tokens[0], tokens[1]))
            } else if (button == "oct") {
                (display.toLong().toString(8))
            } else if (display == "0" || display.length == 1) {
                "0"
            } else {
                display.dropLast(1)
            }

        return if (part.isTwo() && nextDisplay.length > 4) {
            display
        } else {
            nextDisplay
        }
    }
}