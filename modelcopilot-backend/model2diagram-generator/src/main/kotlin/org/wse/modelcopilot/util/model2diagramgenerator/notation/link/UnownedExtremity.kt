package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import kotlin.math.PI

class UnownedExtremity(fill : Boolean, angle : Double): Extremity {
    private var ellipsesPoint : Point
    private val fill: Boolean
    private val dia = 10.0
    private val angle : Double

    init {
        this.fill = fill
        this.angle = manageround(angle)
        ellipsesPoint = Point(-dia/2, 0.0).rotate(Math.PI - this.angle)
    }

    override fun draw(graphic: Graphic) {
        graphic.apply(Position(ellipsesPoint.getX() - dia / 2, ellipsesPoint.getY() - dia / 2)).draw(Ellipse(dia, dia, false))
    }
}