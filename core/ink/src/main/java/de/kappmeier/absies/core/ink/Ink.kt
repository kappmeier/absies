package de.kappmeier.absies.core.ink

/**
 * One pen sample in canvas pixels, with the time it was taken in milliseconds.
 */
data class Point(val x: Float, val y: Float, val t: Long)

/**
 * A single pen stroke: the points in the order they were drawn. Points are
 * normalized to 0..1 of the drawing area, so a stroke renders undistorted at
 * any cell size.
 */
data class Stroke(val points: List<Point>)

/**
 * Who is holding the pen. Each author gets their own layer, so corrections
 * never overwrite the child's strokes.
 */
enum class PenAuthor {
    CHILD,
    CORRECTOR,
}

/**
 * All strokes one author drew in one cell.
 */
data class InkLayer(val author: PenAuthor, val strokes: List<Stroke>)

/**
 * Drops a sample that lies outside the canvas instead of clamping it to the
 * edge, so a stroke never jumps when the pen briefly leaves the drawing area.
 */
fun clipToBounds(point: Point, width: Float, height: Float): Point? =
    if (point.x in 0f..width && point.y in 0f..height) point else null
