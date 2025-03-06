package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * Represents an unowned extremity with a circular shape.
 *
 * @param angle The angle at which the extremity is oriented.
 */
class CircleExtremity(angle: Double) : Extremity(angle) {
    private val dia = 10.0

    init {
        build()
    }

    override fun build() {
        // Round the angle to the nearest cardinal direction
        val angle = manageRound()

        // Calculate the circle's center point and rotate it
        val circlePoint = MCPoint(-dia / 2, 0.0).rotate(Math.PI - this.angle)

        // Create and position the circle
        val circle = Circle(dia).apply {
            startingPoint = MCPoint(circlePoint.x - dia / 2, circlePoint.y - dia / 2)
        }
        elements.add(circle)
    }
}