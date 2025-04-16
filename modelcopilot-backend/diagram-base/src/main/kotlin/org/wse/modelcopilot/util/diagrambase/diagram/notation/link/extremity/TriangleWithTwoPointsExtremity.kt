package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * Represents a default extremity for a link, consisting of a polygon and two circles.
 *
 * @param angle the angle of the extremity.
 */
class TriangleWithTwoPointsExtremity(angle: Double) : Extremity(angle) {
    private val dia = 2.5 // Diameter of the circles
    private val xWing = 12 // Horizontal offset for the polygon
    private val yAperture = 5 // Vertical offset for the polygon

    init {
        build()
    }

    override fun build() {
        // Round the angle to the nearest cardinal direction
        val angle = manageRound()

        // Create a polygon shape for the extremity
        var polygon = Polygon()
        polygon.addPoint(0.0, 0.0) // Starting point
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble()) // Top-left point
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble()) // Bottom-left point
        polygon.addPoint(0.0, 0.0) // Close the shape
        polygon.rotate(Math.PI - angle) // Rotate the polygon

        // Add the polygon to the elements list
        elements.add(polygon)

        // Create and position the first circle
        val circle1 = Circle(dia)
        var circle1Center = MCPoint(-(dia + 2.0 + xWing.toDouble()), -(4.0))
        circle1Center = circle1Center.rotate(Math.PI - angle)
        circle1.startingPoint = circle1Center.add(-dia + 1.0, -dia + 1.0)
        circle1.style.backgroundColor = circle1.style.color

        // Create and position the second circle
        val circle2 = Circle(dia)
        var circle2Center = MCPoint(-(dia + 2.0 + xWing.toDouble()), (4.0))
        circle2Center = circle2Center.rotate(Math.PI - angle)
        circle2.startingPoint = circle2Center.add(-dia + 1.0, -dia + 1.0)
        circle2.style.backgroundColor = circle2.style.color

        // Add the circles to the elements list
        elements.add(circle1)
        elements.add(circle2)
    }
}