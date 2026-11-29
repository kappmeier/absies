package de.kappmeier.absies.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import de.kappmeier.absies.core.ink.Point
import de.kappmeier.absies.core.ink.Stroke as InkStroke
import de.kappmeier.absies.core.ink.clipToBounds

@Composable
fun InkCanvas(
    modifier: Modifier = Modifier,
    strokeColor: Color,
    onStrokeFinished: (InkStroke) -> Unit,
) {
    var currentStroke by remember { mutableStateOf<InkStroke?>(null) }

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                // Track only the first pointer so a second finger (e.g. a palm resting
                // on the screen) does not add points to the stroke.
                val pointerId = down.id
                val points = mutableListOf<Point>()
                fun addPoint(x: Float, y: Float, t: Long) {
                    val clipped = clipToBounds(
                        Point(x, y, t),
                        size.width.toFloat(),
                        size.height.toFloat(),
                    )
                    if (clipped != null && size.width > 0 && size.height > 0) {
                        points.add(
                            Point(clipped.x / size.width, clipped.y / size.height, clipped.t),
                        )
                    }
                }
                addPoint(down.position.x, down.position.y, down.uptimeMillis)

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (change.pressed) {
                        addPoint(change.position.x, change.position.y, change.uptimeMillis)
                    }
                    change.consume()
                    if (!change.pressed) {
                        // The tracked pointer went up - the gesture is complete.
                        if (points.size >= 2) {
                            val stroke = InkStroke(points.toList())
                            currentStroke = stroke
                            onStrokeFinished(stroke)
                        }
                        currentStroke = null
                        break
                    }
                }
            }
        },
    ) {
        val stroke = currentStroke
        if (stroke != null && stroke.points.size >= 2) {
            val path = Path().apply {
                stroke.points.forEachIndexed { index, point ->
                    if (index == 0) {
                        moveTo(point.x * size.width, point.y * size.height)
                    } else {
                        lineTo(point.x * size.width, point.y * size.height)
                    }
                }
            }
            drawPath(
                path,
                strokeColor,
                style = Stroke(
                    width = 8f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}
