package com.nammametro.sahaya.utils

import com.nammametro.sahaya.data.Connection
import com.nammametro.sahaya.data.MetroLine
import com.nammametro.sahaya.data.RouteResult
import com.nammametro.sahaya.data.Station
import java.util.ArrayDeque

class PathFinder(
    private val stations: List<Station>,
    connections: List<Connection>
) {
    private val stationMap = stations.associateBy { it.id }
    private val graph: Map<String, List<Pair<String, Int>>> = buildMap {
        connections.forEach { connection ->
            put(connection.from, (this[connection.from] ?: emptyList()) + (connection.to to connection.minutes))
            put(connection.to, (this[connection.to] ?: emptyList()) + (connection.from to connection.minutes))
        }
    }

    fun shortestRoute(fromId: String, toId: String): RouteResult? {
        if (fromId == toId) return null
        val previous = mutableMapOf<String, String?>()
        val queue = ArrayDeque<String>()
        previous[fromId] = null
        queue.add(fromId)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == toId) break
            graph[current].orEmpty().forEach { (next, _) ->
                if (!previous.containsKey(next)) {
                    previous[next] = current
                    queue.add(next)
                }
            }
        }

        if (!previous.containsKey(toId)) return null

        val ids = mutableListOf<String>()
        var cursor: String? = toId
        while (cursor != null) {
            ids.add(cursor)
            cursor = previous[cursor]
        }
        ids.reverse()

        val routeStations = ids.mapNotNull { stationMap[it] }
        val minutes = ids.zipWithNext().sumOf { (from, to) ->
            graph[from].orEmpty().firstOrNull { it.first == to }?.second ?: 0
        }
        val interchangeIds = routeStations.filterIndexed { index, station ->
            station.line == MetroLine.INTERCHANGE ||
                (index > 0 && routeStations[index - 1].line != station.line && routeStations[index - 1].line != MetroLine.INTERCHANGE) ||
                (index < routeStations.lastIndex && routeStations[index + 1].line != station.line && routeStations[index + 1].line != MetroLine.INTERCHANGE)
        }.map { it.id }.toSet()

        return RouteResult(
            stations = routeStations,
            totalMinutes = minutes,
            fare = calculateFare(routeStations.size),
            interchangeIds = interchangeIds
        )
    }

    private fun calculateFare(stationCount: Int): Int {
        val stationsTravelled = (stationCount - 1).coerceAtLeast(1)
        return when (stationsTravelled) {
            in 1..2 -> 10
            in 3..4 -> 20
            in 5..6 -> 30
            in 7..8 -> 40
            in 9..10 -> 50
            in 11..15 -> 60
            in 16..20 -> 70
            in 21..25 -> 80
            else -> 90
        }
    }
}
