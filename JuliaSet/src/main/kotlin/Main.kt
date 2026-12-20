
package org.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class ViewArea(
    val minX: Double = -1.8,
    val maxX: Double = 1.8,
    val minY: Double = -1.3,
    val maxY: Double = 1.3
)

fun juliaColor(
    x0: Double,
    y0: Double,
    cr: Double,
    ci: Double
): Color {
    var x = x0
    var y = y0
    val maxIterations = 120
    var iteration = 0

    while (x * x + y * y < 4.0 && iteration < maxIterations) {
        val newX = x * x - y * y + cr
        val newY = 2.0 * x * y + ci
        x = newX
        y = newY
        iteration++
    }

    if (iteration == maxIterations) {
        return Color(0xFF080818)
    }

    val t = iteration.toFloat() / maxIterations

    return Color(
        red = (9 * (1 - t) * t * t * t).coerceIn(0f, 1f),
        green = (15 * (1 - t) * (1 - t) * t * t).coerceIn(0f, 1f),
        blue = (8.5f * (1 - t) * (1 - t) * (1 - t) * t).coerceIn(0f, 1f)
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun JuliaApp() {
    var area by remember { mutableStateOf(ViewArea()) }
    var real by remember { mutableFloatStateOf(-0.4f) }
    var imaginary by remember { mutableFloatStateOf(0.6f) }

    var canvasSize by remember { mutableStateOf(IntSize(600, 400)) }
    var selectionStart by remember { mutableStateOf<Offset?>(null) }
    var selectionEnd by remember { mutableStateOf<Offset?>(null) }

    var pixels by remember { mutableStateOf<List<Color>>(emptyList()) }
    var rendering by remember { mutableStateOf(false) }

    LaunchedEffect(area, real, imaginary, canvasSize) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) {
            return@LaunchedEffect
        }

        rendering = true

        val result = withContext(Dispatchers.Default) {
            val output = ArrayList<Color>(
                canvasSize.width * canvasSize.height
            )

            for (py in 0 until canvasSize.height) {
                for (px in 0 until canvasSize.width) {
                    val x = area.minX +
                            px.toDouble() / canvasSize.width *
                            (area.maxX - area.minX)

                    val y = area.minY +
                            py.toDouble() / canvasSize.height *
                            (area.maxY - area.minY)

                    output.add(
                        juliaColor(
                            x,
                            y,
                            real.toDouble(),
                            imaginary.toDouble()
                        )
                    )
                }
            }

            output
        }

        pixels = result
        rendering = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF202030))
            .padding(12.dp)
    ) {
        Text(
            "Множество Жюлиа",
            color = Color.White,
            style = MaterialTheme.typography.h5
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                area = ViewArea()
            }) {
                Text("Сбросить масштаб")
            }

            Button(onClick = {
                real = -0.4f
                imaginary = 0.6f
                area = ViewArea()
            }) {
                Text("Начальные настройки")
            }
        }

        Text(
            "Параметр c: ${"%.2f".format(real)} + ${"%.2f".format(imaginary)}i",
            color = Color.White
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Re:", color = Color.White)

            Slider(
                value = real,
                onValueChange = { real = it },
                valueRange = -1f..1f,
                modifier = Modifier.weight(1f)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Im:", color = Color.White)

            Slider(
                value = imaginary,
                onValueChange = { imaginary = it },
                valueRange = -1f..1f,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            "Колёсико мыши — масштаб. Выдели область мышью для приближения.",
            color = Color.LightGray
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged {
                        canvasSize = IntSize(it.width, it.height)
                    }
                    .pointerInput(area, canvasSize) {
                        detectDragGestures(
                            onDragStart = {
                                selectionStart = it
                                selectionEnd = it
                            },
                            onDrag = { change, _ ->
                                selectionEnd = change.position
                            },
                            onDragEnd = {
                                val start = selectionStart
                                val end = selectionEnd

                                if (start != null && end != null) {
                                    val left = minOf(start.x, end.x)
                                    val right = maxOf(start.x, end.x)
                                    val top = minOf(start.y, end.y)
                                    val bottom = maxOf(start.y, end.y)

                                    if (right - left > 5 &&
                                        bottom - top > 5
                                    ) {
                                        val x1 = area.minX +
                                                left / canvasSize.width *
                                                (area.maxX - area.minX)

                                        val x2 = area.minX +
                                                right / canvasSize.width *
                                                (area.maxX - area.minX)

                                        val y1 = area.minY +
                                                top / canvasSize.height *
                                                (area.maxY - area.minY)

                                        val y2 = area.minY +
                                                bottom / canvasSize.height *
                                                (area.maxY - area.minY)

                                        area = ViewArea(
                                            minOf(x1, x2),
                                            maxOf(x1, x2),
                                            minOf(y1, y2),
                                            maxOf(y1, y2)
                                        )
                                    }
                                }

                                selectionStart = null
                                selectionEnd = null
                            }
                        )
                    }
                    .onPointerEvent(PointerEventType.Scroll) { event ->
                        val delta = event.changes
                            .firstOrNull()
                            ?.scrollDelta
                            ?.y ?: 0f

                        val factor = if (delta < 0) 0.8 else 1.25

                        val centerX = (area.minX + area.maxX) / 2
                        val centerY = (area.minY + area.maxY) / 2

                        val newWidth =
                            (area.maxX - area.minX) * factor

                        val newHeight =
                            (area.maxY - area.minY) * factor

                        area = ViewArea(
                            centerX - newWidth / 2,
                            centerX + newWidth / 2,
                            centerY - newHeight / 2,
                            centerY + newHeight / 2
                        )
                    }
            ) {
                if (pixels.isNotEmpty()) {
                    val stepX = size.width / canvasSize.width
                    val stepY = size.height / canvasSize.height

                    for (py in 0 until canvasSize.height) {
                        for (px in 0 until canvasSize.width) {
                            val index = py * canvasSize.width + px

                            if (index < pixels.size) {
                                drawRect(
                                    color = pixels[index],
                                    topLeft = Offset(
                                        px * stepX,
                                        py * stepY
                                    ),
                                    size = Size(
                                        stepX + 0.5f,
                                        stepY + 0.5f
                                    )
                                )
                            }
                        }
                    }
                }

                val start = selectionStart
                val end = selectionEnd

                if (start != null && end != null) {
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(
                            minOf(start.x, end.x),
                            minOf(start.y, end.y)
                        ),
                        size = Size(
                            abs(end.x - start.x),
                            abs(end.y - start.y)
                        ),
                        style = Stroke(2f)
                    )
                }
            }

            if (rendering) {
                Text(
                    "Вычисление...",
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }
        }
    }
}

fun main() = application {
    Window(ыыыы
        onCloseRequest = ::exitApplication,
        title = "Множество Жюлиа"
    ) {
        MaterialTheme {
            JuliaApp()
        }
    }
}


