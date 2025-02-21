package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon

class DiamondExtremity(angle : Double) : Extremity(angle) {
    private var polygon = Polygon()

    init {
        var angle = manageRound()
        polygon.addPoint(0.0, 0.0)
        val xWing = 6
        val yAperture = 4
        polygon.addPoint(xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint((xWing * 2).toDouble(), 0.0)
        polygon.addPoint(xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)

        polygon.rotate(Math.PI * 2 - angle)
        polygon = polygon.translate(0.0, 0.0)
    }
}