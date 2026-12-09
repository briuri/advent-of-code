package buri.aoc.y26.d09

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.Pathfinder
import buri.aoc.common.position.Grid
import buri.aoc.common.position.Point2D
import org.junit.Test

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(290521, 1)
        assertRun(50104, 2)
        assertRun(1853455, 3)
        assertRun(8203509161, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(662985, 1)
        assertRun(2663193, 3)
        assertRun(8815062721, 0, true)
    }

    val traceGraphics = mapOf(
        '.' to '.',
        '#' to '●',
        '|' to '│',
        '-' to '─',
        'F' to '┌',
        '7' to '┐',
        'L' to '└',
        'J' to '┘'
    )
    val allTraces = setOf('│', '─', '┌', '┐', '└', '┘')
    val printTimes = mapOf(
        '.' to 0,
        '●' to 0,
        '│' to 2,
        '─' to 3,
        '┌' to 5,
        '┐' to 7,
        '└' to 11,
        '┘' to 13
    )

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        var grid = Grid.fromCharInput(input)
        for (y in grid.yRange) {
            for (x in grid.xRange) {
                if (grid[x, y] in traceGraphics.keys) {
                    grid[x, y] = traceGraphics[grid[x, y]]!!
                }
            }
        }
        val traceOptions = mutableMapOf<Point2D<Int>, MutableList<Char>>()
        grid.filter { it == '.' }.forEach { traceOptions[it] = allTraces.toMutableList() }
        grid.fill(part, traceOptions)
        if (part.isTwo()) {
            grid = fillLoop(part, grid, traceOptions)
        }

        // Calculate the print time.
        var sum = 0L
        for (y in grid.yRange) {
            for (x in grid.xRange) {
                val factor = (y + 1) + (x) * 1000
                val time = printTimes[grid[x, y]]!! * factor
                sum += time
            }
        }
        return sum
    }

    fun fillLoop(part: Part, grid: Grid<Char>, traceOptions: MutableMap<Point2D<Int>, MutableList<Char>>): Grid<Char> {
        val loopLength = grid.width * grid.height - grid.count { it == '●' }
        val frontier = mutableListOf<State>()
        frontier.add(State(grid, traceOptions))

        while (frontier.isNotEmpty()) {
            val current = frontier.removeFirst()

            current.grid.fill(part, current.traceOptions)
            if (current.traceOptions.isEmpty()) {
                val pathfinder = Pathfinder<Point2D<Int>> { p ->
                    current.grid.getConnections(p)
                }
                val start = current.grid.filter { it != '●' }.first()
                val cameFrom = pathfinder.exploreFrom(start)
                if (cameFrom.keys.size == loopLength) {
                    return current.grid
                }
            } else {
                val (p, pChoices) = current.traceOptions.toList().first()
                for (choice in pChoices) {
                    val nextGrid = current.grid.copy()
                    nextGrid[p] = choice
                    // Deep copy
                    val nextChoices = current.traceOptions.mapValuesTo(mutableMapOf()) { (_, list) ->
                        list.toMutableList()
                    }
                    nextChoices.remove(p)
                    frontier.addFirst(State(nextGrid, nextChoices))
                }
            }
        }
        throw Exception("Could not find a loop.")
    }

    // Iteratively attempts to fill the grid by removing illegal values.
    fun Grid<Char>.fill(part: Part, traceOptions: MutableMap<Point2D<Int>, MutableList<Char>>) {
        val visited = mutableSetOf<String>()
        while (true) {
            val key = toString()
            if (key in visited) {
                break
            }
            visited.add(key)
            for ((p, options) in traceOptions) {
                val all = getAllNeighbors(p)
                val n = safeGet(all, "n")
                val e = safeGet(all, "e")
                val s = safeGet(all, "s")
                val w = safeGet(all, "w")

                // Must Turn
                if (n in listOf('└', '─', '┘', '●', null)) {
                    options.removeAll(listOf('└', '│', '┘'))
                }
                if (e in listOf('┌', '│', '└', '●', null)) {
                    options.removeAll(listOf('┌', '─', '└'))
                }
                if (s in listOf('┌', '─', '┐', '●', null)) {
                    options.removeAll(listOf('┌', '│', '┐'))
                }
                if (w in listOf('┐', '│', '┘', '●', null)) {
                    options.removeAll(listOf('┐', '─', '┘'))
                }

                // Can't Turn
                if (n in listOf('┌', '│', '┐')) {
                    options.removeAll(listOf('┌', '─', '┐'))
                }
                if (e in listOf('┐', '─', '┘')) {
                    options.removeAll(listOf('┐', '│', '┘'))
                }
                if (s in listOf('└', '│', '┘')) {
                    options.removeAll(listOf('└', '─', '┘'))
                }
                if (w in listOf('┌', '─', '└')) {
                    options.removeAll(listOf('┌', '│', '└'))
                }

                // Special Case: Avoid smaller closed loops.
                if (part.isTwo() && options.size > 1) {
                    if (n in listOf('┌', '│', '┐')) {
                        val endpoint = this.walk(p, all["n"]!!)
                        if (endpoint == all["w"]!!) {
                            options.remove('┘')
                        }
                        if (endpoint == all["e"]!!) {
                            options.remove('└')
                        }
                    }
                    if (e in listOf('┐', '─', '┘')) {
                        val endpoint = this.walk(p, all["e"]!!)
                        if (endpoint == all["n"]!!) {
                            options.remove('└')
                        }
                        if (endpoint == all["s"]!!) {
                            options.remove('┌')
                        }
                    }
                    if (s in listOf('└', '│', '┘')) {
                        val endpoint = this.walk(p, all["s"]!!)
                        if (endpoint == all["w"]!!) {
                            options.remove('┐')
                        }
                        if (endpoint == all["e"]!!) {
                            options.remove('┌')
                        }
                    }
                    if (w in listOf('┌', '─', '└')) {
                        val endpoint = this.walk(p, all["w"]!!)
                        if (endpoint == all["n"]!!) {
                            options.remove('┘')
                        }
                        if (endpoint == all["s"]!!) {
                            options.remove('┐')
                        }
                    }
                }
            }
            // If only 1 option is left, write to grid.
            for ((p, options) in traceOptions.filter { it.value.size == 1 }) {
                this[p] = options.first()
                traceOptions.remove(p)
            }
        }
    }

    // Walks along a route and returns the first damaged trace.
    fun Grid<Char>.walk(origin: Point2D<Int>, start: Point2D<Int>): Point2D<Int> {
        val pathfinder = Pathfinder<Point2D<Int>> { p ->
            getConnections(p)
        }
        val cameFrom = pathfinder.exploreFrom(start).keys.filter { it != origin }.associateWith { this[it] }
        return cameFrom.toList().first { it.second == '.' }.first
    }

    // Returns null if the point is outside the grid.
    fun Grid<Char>.safeGet(all: Map<String, Point2D<Int>>, key: String): Char? {
        val p = all[key]!!
        return if (this.isInBounds(p)) {
            this[p]
        } else {
            null
        }
    }

    // Returns all neighbors as mapped points.
    fun getAllNeighbors(p: Point2D<Int>): Map<String, Point2D<Int>> {
        return mapOf(
            "n" to Point2D(p.x, p.y - 1),
            "e" to Point2D(p.x + 1, p.y),
            "s" to Point2D(p.x, p.y + 1),
            "w" to Point2D(p.x - 1, p.y)
        )
    }

    // Finds connected neighbors for Part 2.
    fun Grid<Char>.getConnections(p: Point2D<Int>): List<Point2D<Int>> {
        val all = getAllNeighbors(p)
        val neighbors = when (this[p]) {
            '│' -> listOf(all["n"]!!, all["s"]!!)
            '─' -> listOf(all["w"]!!, all["e"]!!)
            '┌' -> listOf(all["e"]!!, all["s"]!!)
            '┐' -> listOf(all["w"]!!, all["s"]!!)
            '└' -> listOf(all["n"]!!, all["e"]!!)
            '┘' -> listOf(all["n"]!!, all["w"]!!)
            else -> listOf()
        }
        return neighbors.filter { this.isInBounds(it) }
    }
}

class State(val grid: Grid<Char>, val traceOptions: MutableMap<Point2D<Int>, MutableList<Char>>) {
    override fun toString(): String {
        return "$grid $traceOptions"
    }
}