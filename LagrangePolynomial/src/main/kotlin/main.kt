
package org.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

data class Point(val x: Double, val y: Double)

fun lagrange(points: List<Point>, x: Double): Double {
    var result = 0.0

    for (i in points.indices) {
        var term = points[i].y

        for (j in points.indices) {
            if (i != j) {
                term *= (x - points[j].x) /
                        (points[i].x - points[j].x)
            }
        }

        result += term
    }

    return result
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Интерполяция Лагранжа"
    ) {
        var points by remember { mutableStateOf(listOf<Point>()) }

        var xMin by remember { mutableStateOf("-10") }
        var xMax by remember { mutableStateOf("10") }
        var yMin by remember { mutableStateOf("-10") }
        var yMax by remember { mutableStateOf("10") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(12.dp)
        ) {
            Text("Интерполяция Лагранжа")

            Row {
                OutlinedTextField(
                    value = xMin,
                    onValueChange = { xMin = it },
                    label = { Text("X min") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = xMax,
                    onValueChange = { xMax = it },
                    label = { Text("X max") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = yMin,
                    onValueChange = { yMin = it },
                    label = { Text("Y min") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = yMax,
                    onValueChange = { yMax = it },
                    label = { Text("Y max") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row {
                Button(onClick = { points = emptyList() }) {
                    Text("Очистить точки")
                }

                Spacer(Modifier.width(12.dp))
                Text("Точек: ${points.size}")
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(xMin, xMax, yMin, yMax) {
                        detectTapGestures { tap ->
                            val minX = xMin.toDoubleOrNull() ?: -10.0
                            val maxX = xMax.toDoubleOrNull() ?: 10.0
                            val minY = yMin.toDoubleOrNull() ?: -10.0
                            val maxY = yMax.toDoubleOrNull() ?: 10.0

                            if (maxX > minX && maxY > minY) {
                                val x = minX +
                                        tap.x / size.width * (maxX - minX)
                                val y = maxY -
                                        tap.y / size.height * (maxY - minY)

                                points = points + Point(x, y)
                            }
                        }
                    }
            ) {
                val minX = xMin.toDoubleOrNull() ?: -10.0
                val maxX = xMax.toDoubleOrNull() ?: 10.0
                val minY = yMin.toDoubleOrNull() ?: -10.0
                val maxY = yMax.toDoubleOrNull() ?: 10.0

                if (maxX <= minX || maxY <= minY) return@Canvas

                fun screenX(x: Double): Float =
                    ((x - minX) / (maxX - minX) * size.width).toFloat()

                fun screenY(y: Double): Float =
                    (size.height -
                            (y - minY) / (maxY - minY) * size.height).toFloat()

                if (minX <= 0 && maxX >= 0) {
                    val axisX = screenX(0.0)
                    drawLine(
                        Color.LightGray,
                        Offset(axisX, 0f),
                        Offset(axisX, size.height),
                        strokeWidth = 2f
                    )
                }

                if (minY <= 0 && maxY >= 0) {
                    val axisY = screenY(0.0)
                    drawLine(
                        Color.LightGray,
                        Offset(0f, axisY),
                        Offset(size.width, axisY),
                        strokeWidth = 2f
                    )
                }

                points.forEach { point ->
                    drawCircle(
                        Color.Red,
                        radius = 6f,
                        center = Offset(
                            screenX(point.x),
                            screenY(point.y)
                        )
                    )
                }

                if (points.size >= 2 &&
                    points.map { it.x }.distinct().size == points.size
                ) {
                    val step = (maxX - minX) / 500.0
                    var previous: Offset? = null

                    for (i in 0..500) {
                        val x = minX + i * step
                        val y = lagrange(points, x)

                        if (y.isFinite()) {
                            val current = Offset(screenX(x), screenY(y))

                            if (previous != null) {
                                drawLine(
                                    Color.Blue,
                                    previous,
                                    current,
                                    strokeWidth = 2f
                                )
                            }

                            previous = current
                        } else {
                            previous = null
                        }
                    }
                }
            }
        }
    }
}
