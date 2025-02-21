package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon

class TriangleExtremity (angle : Double): Extremity(angle) {
    private var polygon = Polygon()
    private val xWing = 12
    private val yAperture = 5

    init {
        val angle = manageRound()

        polygon.addPoint(0.0, 0.0)
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)
        polygon.rotate(Math.PI - angle)

        elements.add(polygon)
    }
}
