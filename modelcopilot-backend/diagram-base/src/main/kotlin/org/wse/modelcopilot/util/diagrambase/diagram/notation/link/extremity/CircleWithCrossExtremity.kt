package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * Represents an owned extremity of a diagram link.
 *
 * This class extends [Extremity] and is used to define the graphical representation
 * of an owned extremity, which typically consists of a circle and two polygons.
 *
 * @property angle The angle at which the extremity is oriented.
 */
class CircleWithCrossExtremity(angle: Double) : Extremity(angle) {
    private var ellipsesPoint: MCPoint
    private val dia = 10.0

    init {
        // Calculate the adjusted angle and initialize the extremity's graphical elements.
        val angle = manageRound()
        ellipsesPoint = MCPoint(-dia / 2, 0.0).rotate(Math.PI - angle)
        build()
    }

    override fun build() {
        val circle = Circle(dia)
        circle.startingPoint = MCPoint(ellipsesPoint.x - dia / 2, ellipsesPoint.y - dia / 2)

        // Create and configure the polygons for the extremity.
        val p1 = Polygon()
        val p2 = Polygon()

        p1.addPoint(-dia / 2, dia / 2)
        p1.addPoint(-dia / 2, -dia / 2)
        p2.addPoint(-dia, 0.0)
        p2.addPoint(0.0, 0.0)

        // Rotate the polygons to match the extremity's orientation.
        p1.rotate(Math.PI - angle)
        p2.rotate(Math.PI - angle)

        // Add the graphical elements to the extremity.
        elements.add(circle)
        elements.add(p1)
        elements.add(p2)
    }
}