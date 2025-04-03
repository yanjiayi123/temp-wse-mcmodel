package org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape

/**
 * A circle shape, defined by its radius and optional arc parameters.
 *
 * @param radius the radius of the circle.
 * @param start the starting angle of the arc in degrees (default is 0.0).
 * @param extend the extent of the arc in degrees (default is 0.0).
 */
class Circle(
    radius: Double,
    start: Double = 0.0,
    extend: Double = 0.0
) : Ellipse(radius, radius, start, extend) {
    override fun build() {}
}