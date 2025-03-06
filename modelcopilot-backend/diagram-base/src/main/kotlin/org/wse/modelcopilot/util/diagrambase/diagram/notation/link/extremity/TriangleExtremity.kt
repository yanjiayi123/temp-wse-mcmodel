package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon

/**
 * Represents a triangular extremity of a diagram link.
 *
 * This class extends [Extremity] and is used to define the graphical representation
 * of a triangular extremity, which consists of a polygon shaped like a triangle.
 *
 * @property angle The angle at which the extremity is oriented.
 */
class TriangleExtremity(angle: Double) : Extremity(angle) {
    private var polygon = Polygon()
    private val xWing = 12
    private val yAperture = 5

    init {
        build()
    }

    override fun build() {
        // Calculate the adjusted angle and initialize the extremity's graphical elements.
        val angle = manageRound()

        // Configure the polygon to form a triangle shape.
        polygon.addPoint(0.0, 0.0)
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)
        polygon.rotate(Math.PI - angle)

        // Add the polygon to the extremity's graphical elements.
        elements.add(polygon)
    }
}