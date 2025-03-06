package org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape

/**
 * A rectangle shape defined by its width, height, and optional rounded corners.
 *
 * @param width the width of the rectangle.
 * @param height the height of the rectangle.
 * @param rounded the radius of the rounded corners (default is 0.0, no rounding).
 */
class Rectangle(
    val width: Double,
    val height: Double,
    val rounded: Double = 0.0
) : Shape() {
    override fun build() {}
}