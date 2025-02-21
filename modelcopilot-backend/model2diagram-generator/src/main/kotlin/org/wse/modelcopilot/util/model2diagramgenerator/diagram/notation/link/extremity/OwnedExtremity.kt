package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

class OwnedExtremity(angle : Double): Extremity(angle) {
    private var ellipsesPoint : MCPoint
    private val dia = 10.0

    init {
        val angle = manageRound()
        ellipsesPoint = MCPoint(-dia/2, 0.0).rotate(Math.PI - angle)
        val circle = Circle(dia)
        circle.startingPoint = MCPoint(ellipsesPoint.x - dia / 2, ellipsesPoint.y - dia / 2)

        val p1 = Polygon()
        val p2 = Polygon()

        p1.addPoint(-dia/2,dia / 2)
        p1.addPoint(-dia/2,-dia / 2)
        p2.addPoint(-dia, 0.0)
        p2.addPoint(0.0, 0.0)

        p1.rotate(Math.PI - angle)
        p2.rotate(Math.PI - angle)

        elements.add(circle)
        elements.add(p1)
        elements.add(p2)
    }
}