
abstract class Transport(
    val speed: Double,
    val costPerKm: Double
)

class LandTransport : Transport(100.0, 10.0)
class WaterTransport : Transport(40.0, 5.0)
class AirTransport : Transport(800.0, 15.0)

enum class TransportType {
    LAND, WATER, AIR
}

data class Point(val name: String)

data class Road(
    val from: Int,
    val to: Int,
    val distance: Double,
    val type: TransportType
)

val points = listOf(
    Point("Moscow"),
    Point("Kazan"),
    Point("Sochi"),
    Point("Saint Petersburg"),
    Point("Novosibirsk")
)

val transports = mapOf(
    TransportType.LAND to LandTransport(),
    TransportType.WATER to WaterTransport(),
    TransportType.AIR to AirTransport()
)

val roads = listOf(
    Road(0, 1, 800.0, TransportType.LAND),
    Road(0, 1, 720.0, TransportType.AIR),
    Road(1, 2, 1300.0, TransportType.WATER),
    Road(1, 3, 900.0, TransportType.LAND),
    Road(3, 2, 2200.0, TransportType.AIR),
    Road(2, 4, 2500.0, TransportType.LAND),
    Road(3, 4, 3100.0, TransportType.AIR)
)

fun findCheapestRoute(start: Int, finish: Int): List<Road>? {
    val n = points.size
    val costs = DoubleArray(n) { Double.POSITIVE_INFINITY }
    val visited = BooleanArray(n)
    val previousRoad = arrayOfNulls<Road>(n)

    costs[start] = 0.0

    while (true) {
        var current = -1
        var minCost = Double.POSITIVE_INFINITY

        for (i in 0 until n) {
            if (!visited[i] && costs[i] < minCost) {
                current = i
                minCost = costs[i]
            }
        }

        if (current == -1 || current == finish) break

        visited[current] = true

        for (road in roads) {
            val next = when (current) {
                road.from -> road.to
                road.to -> road.from
                else -> continue
            }

            val transport = transports[road.type] ?: continue
            val newCost = costs[current] +
                    road.distance * transport.costPerKm

            if (newCost < costs[next]) {
                costs[next] = newCost
                previousRoad[next] = Road(
                    current,
                    next,
                    road.distance,
                    road.type
                )
            }
        }
    }

    if (costs[finish] == Double.POSITIVE_INFINITY) return null

    val route = mutableListOf<Road>()
    var current = finish

    while (current != start) {
        val road = previousRoad[current] ?: return null
        route.add(road)
        current = road.from
    }

    return route.reversed()
}

fun main() {
    println("Available cities:")

    for (i in points.indices) {
        println("$i - ${points[i].name}")
    }

    print("Enter starting city: ")
    val start = readlnOrNull()?.toIntOrNull()

    print("Enter destination city: ")
    val finish = readlnOrNull()?.toIntOrNull()

    if (start == null || finish == null ||
        start !in points.indices || finish !in points.indices
    ) {
        println("Incorrect city number")
        return
    }

    if (start == finish) {
        println("You are already in this city!")
        return
    }

    val route = findCheapestRoute(start, finish)

    if (route == null) {
        println("Route not found")
        return
    }

    var totalDistance = 0.0
    var totalCost = 0.0
    var totalTime = 0.0

    println("\nYour route:")

    for (road in route) {
        val transport = transports[road.type] ?: continue

        val cost = road.distance * transport.costPerKm
        val time = road.distance / transport.speed

        totalDistance += road.distance
        totalCost += cost
        totalTime += time

        println("${points[road.from].name} -> ${points[road.to].name}")
        println("Transport: ${road.type}")
        println("Distance: ${road.distance} km")
        println("Cost: $cost")
        println("Time: $time hours")
        println()
    }

    println("RESULT")
    println("Total distance: $totalDistance km")
    println("Total cost: $totalCost")
    println("Total time: $totalTime hours")
}
