package org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

class UnownedExtremity(angle : Double): Extremity(angle) {
    private val dia = 10.0

    init {
        val angle = manageRound()
        val circlePoint = MCPoint(-dia/2, 0.0).rotate(Math.PI - this.angle)
        val circle = Circle(dia)
        circle.startingPoint = MCPoint(circlePoint.x - dia / 2, circlePoint.y - dia / 2)
        elements.add(circle)
    }
}