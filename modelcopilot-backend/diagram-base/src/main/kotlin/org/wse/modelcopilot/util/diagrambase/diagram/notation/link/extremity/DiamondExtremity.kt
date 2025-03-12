package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon

/**
 * Represents a diamond-shaped extremity for a link.
 *
 * @param angle the angle of the extremity.
 */
class DiamondExtremity(val fill : Boolean, angle: Double) : Extremity(angle) {
    private val xWing = 4
    private val yAperture = 2.5

    init {
        build()
    }

    override fun build() {
        // Round the angle to the nearest cardinal direction
        val angle = manageRound()

        // Create a diamond shape using a polygon
        var polygon = Polygon()
        polygon.addPoint(0.0, 0.0) // Starting point
        polygon.addPoint(xWing.toDouble(), -yAperture.toDouble()) // Top-right point
        polygon.addPoint((xWing * 2).toDouble(), 0.0) // Bottom-right point
        polygon.addPoint(xWing.toDouble(), yAperture.toDouble()) // Bottom-left point
        polygon.addPoint(0.0, 0.0) // Close the shape

        // Rotate the polygon based on the angle
        polygon.rotate(Math.PI * 2 - angle)

        // Translate the polygon to the starting point
        polygon = polygon.translate(startingPoint.x, startingPoint.y)

        if(fill) {
            polygon.style.backgroundColor = polygon.style.color
        }

        // Add the polygon to the elements list
        elements.add(polygon)
    }


}