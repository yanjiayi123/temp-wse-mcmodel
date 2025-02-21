package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint


class DefExtremity(angle : Double) : Extremity(angle) {
    private val dia = 2.5
    private val xWing = 12
    private val yAperture = 5

    init {
        val angle = manageRound()
        var polygon = Polygon()
        polygon.addPoint(0.0, 0.0)
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)
        polygon.rotate(Math.PI - this.angle)
        polygon = polygon.translate(startingPoint.x, startingPoint.y)

        elements.add(polygon)
        val circle1 = Circle(dia)
        circle1.startingPoint = MCPoint(-(dia + 2.0 + xWing.toDouble()), -(4.0)).rotate(Math.PI - this.angle)
        val circle2 = Circle(dia)
        circle2.startingPoint = MCPoint(-(dia + 2.0 + xWing.toDouble()), (4.0)).rotate(Math.PI - this.angle)
        elements.add(circle1)
        elements.add(circle2)
    }
}