package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * Represents a reference extremity with a polygon and four circles.
 *
 * @param angle The angle at which the extremity is oriented.
 */
//todo 应将箭头和后面图案提取出一个公共类
class TriangleWithFourPointsExtremity(angle: Double) : Extremity(angle) {
    private val dia = 2.5
    private val xWing = 12
    private val yAperture = 5

    init {
        build()
    }

    override fun build() {
        // Round the angle to the nearest cardinal direction
        val angle = manageRound()

        // Create a polygon shape for the extremity
        val polygon = Polygon().apply {
            addPoint(0.0, 0.0) // Starting point
            addPoint(-xWing.toDouble(), yAperture.toDouble()) // Top-left point
            addPoint(-xWing.toDouble(), -yAperture.toDouble()) // Bottom-left point
            addPoint(0.0, 0.0) // Close the shape
            rotate(Math.PI - angle) // Rotate the polygon
        }
        elements.add(polygon)

        // Create and position four circles
        listOf(
            MCPoint(-(dia + 2.0 + xWing.toDouble()), -(4.0)), // Circle 1
            MCPoint(-(dia + 2.0 + xWing.toDouble()), (4.0)),  // Circle 2
            MCPoint(-(dia * 2 + 4.0 + xWing.toDouble()), -(4.0)), // Circle 3
            MCPoint(-(dia * 2 + 4.0 + xWing.toDouble()), (4.0))   // Circle 4
        ).forEach { center ->
            val circle = Circle(dia).apply {
                startingPoint = center.rotate(Math.PI - angle).add(-dia + 1.0, -dia + 1.0)
                style.backgroundColor = style.color
            }
            elements.add(circle)
        }
    }


}