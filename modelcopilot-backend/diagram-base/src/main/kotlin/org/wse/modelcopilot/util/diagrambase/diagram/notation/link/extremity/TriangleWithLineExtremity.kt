package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import java.awt.geom.AffineTransform

/**
 * Represents a redefined extremity of a diagram link.
 *
 * This class extends [Extremity] and is used to define the graphical representation
 * of a redefined extremity, which typically consists of a polygon and a line.
 *
 * @property angle The angle at which the extremity is oriented.
 */
class TriangleWithLineExtremity(angle: Double) : Extremity(angle) {
    private var polygon = Polygon()
    private var linePoints = ArrayList<MCPoint>()
    private val xWing = 12.0
    private val yAperture = 5.0

    init {
        build()
    }

    override fun build() {
        // Calculate the adjusted angle and initialize the extremity's graphical elements.
        val angle = manageRound()

        // Configure the polygon for the extremity.
        polygon.addPoint(0.0, 0.0)
        polygon.addPoint(-xWing, -yAperture)
        polygon.addPoint(-xWing, yAperture)
        polygon.addPoint(0.0, 0.0)
        polygon.rotate(Math.PI - angle)

        // Configure the line points for the extremity.
        linePoints.add(MCPoint(-3.0 - xWing, yAperture))
        linePoints.add(MCPoint(-3.0 - xWing, -yAperture))
        val rotate = AffineTransform.getRotateInstance(Math.PI - angle)
        for (i in linePoints.indices) linePoints[i] = linePoints[i].transform(rotate)

        // Create and configure the line polygon.
        val line = Polygon()
        line.addPoint(linePoints[0])
        line.addPoint(linePoints[1])

        // Add the graphical elements to the extremity.
        elements.add(polygon)
        elements.add(line)
    }
}