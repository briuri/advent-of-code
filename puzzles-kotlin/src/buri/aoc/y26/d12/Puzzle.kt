package buri.aoc.y26.d12

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.Pathfinder
import buri.aoc.common.countSteps
import buri.aoc.common.position.Grid
import buri.aoc.common.position.Point2D
import org.junit.Test
import java.util.*

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(19472200, 1)
        assertRun(1106451319032236, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val rooms = mutableListOf<Room>()
        val roomSeparators = input.mapIndexedNotNull { index, it ->
            if ("Room" in it) {
                index
            } else {
                null
            }
        }
        for (i in roomSeparators.indices) {
            val start = roomSeparators[i]
            val end = if (i == roomSeparators.lastIndex) {
                input.size
            } else {
                roomSeparators[i + 1] - 2
            }
            rooms.add(Room(input.subList(start, end)))
        }

        repeat(9) {
            collapse(rooms)
        }
        
        val path = Pair(Side.W, Side.E)
        val workshop = rooms.first { it.key == 'T' }
        return workshop.links[path]!!
    }

    fun collapse(rooms: List<Room>) {
        val oldLinks = rooms.associate { it.key to it.links }
        for (room in rooms) {
            val newLinks = mutableMapOf<Pair<Side, Side>, Long>()
            for ((startSide, startTile) in room.exits) {
                val startState = State(startTile, startSide, 0)
                val bestSoFar = mutableMapOf<Pair<Point2D<Int>, Side>, Long>()
                bestSoFar[startState.key] = startState.steps

                val frontier = PriorityQueue<State>(compareBy { it.steps })
                frontier.add(startState)
                while (frontier.isNotEmpty()) {
                    val current = frontier.poll()
                    val tileKey = room.recursiveGrid[current.tile]
                    val tileLinks = oldLinks[tileKey]!!

                    for (nextSide in Side.entries.filter { it != current.side }) {
                        val linkKey = Pair(current.side, nextSide)
                        // We can get to this exit from here.
                        if (linkKey in tileLinks.keys) {
                            val bestKey = Pair(current.tile, nextSide)
                            val nextSteps = current.steps + tileLinks[linkKey]!!
                            bestSoFar.putIfAbsent(bestKey, Long.MAX_VALUE)
                            if (nextSteps < bestSoFar[bestKey]!!) {
                                bestSoFar[bestKey] = nextSteps
                                frontier.add(State(current.tile, nextSide, nextSteps))
                            }
                        }
                    }
                    // Or we can leave this tile.
                    val nextTile = when (current.side) {
                        Side.N -> Point2D(current.tile.x, current.tile.y - 1)
                        Side.E -> Point2D(current.tile.x + 1, current.tile.y)
                        Side.S -> Point2D(current.tile.x, current.tile.y + 1)
                        else -> Point2D(current.tile.x - 1, current.tile.y)
                    }
                    if (room.recursiveGrid.isInBounds(nextTile)) {
                        val nextSide = current.side.reverse()
                        val bestKey = Pair(nextTile, nextSide)
                        val nextSteps = current.steps + 1
                        bestSoFar.putIfAbsent(bestKey, Long.MAX_VALUE)
                        if (nextSteps < bestSoFar[bestKey]!!) {
                            bestSoFar[bestKey] = nextSteps
                            frontier.add(State(nextTile, current.side.reverse(), nextSteps))
                        }
                    }
                }
                // Summarize the results of these explorations in context of the entire grid with 4 exits.
                for ((endSide, finalTile) in room.exits.filter { it.key != startSide }) {
                    val bestKey = Pair(finalTile, endSide)
                    if (bestKey in bestSoFar.keys) {
                        newLinks[Pair(startSide, endSide)] = bestSoFar[bestKey]!!
                    }
                }
            }
            room.links = newLinks
        }
    }
}

class State(val tile: Point2D<Int>, val side: Side, val steps: Long) {
    val key = Pair(tile, side)
    override fun toString(): String {
        return "($tile $side=$steps)"
    }
}

class Room(rawInput: List<String>) {
    val key = rawInput.first().split("Room \"")[1].take(1)[0]
    val recursiveGrid: Grid<Char>
    val mundaneGrid: Grid<Char>
    val exits = mutableMapOf<Side, Point2D<Int>>()
    var links = mutableMapOf<Pair<Side, Side>, Long>()

    val width: Int
    val height: Int

    init {
        val gridSeparators = rawInput.mapIndexedNotNull { index, it ->
            if (it == "") {
                index
            } else {
                null
            }
        }
        recursiveGrid = Grid.fromCharInput(rawInput.subList(gridSeparators[0] + 1, gridSeparators[1]))
        mundaneGrid = Grid.fromCharInput(rawInput.subList(gridSeparators[1] + 1, rawInput.size))
        width = recursiveGrid.width
        height = recursiveGrid.height
        exits[Side.N] = Point2D(width / 2, 0)
        exits[Side.E] = Point2D(width - 1, height / 2)
        exits[Side.S] = Point2D(width / 2, height - 1)
        exits[Side.W] = Point2D(0, height / 2)


        val pathfinder = Pathfinder<Point2D<Int>> { current ->
            mundaneGrid.getNeighbors(current).filter { mundaneGrid[it] != '#' }
        }
        for (side in Side.entries) {
            val start = exits[side]!!
            val cameFrom = pathfinder.exploreFrom(start)
            for (side2 in Side.entries.filter { it != side }) {
                val end = exits[side2]!!
                if (end in cameFrom.keys) {
                    links[Pair(side, side2)] = cameFrom.countSteps(start, end).toLong()
                }
            }
        }
    }
}

enum class Side {
    N, E, S, W;

    fun reverse(): Side {
        return when (this) {
            N -> S
            E -> W
            S -> N
            else -> E
        }
    }
}