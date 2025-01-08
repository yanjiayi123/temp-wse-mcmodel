package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import kotlin.math.PI

class OwnedExtremity(fill : Boolean, angle : Double): Extremity {
    private var ellipsesPoint : Point
    private var p1 = Polygon()
    private var p2 = Polygon()
    private val fill: Boolean
    private val dia = 10.0
    private val angle : Double

    init {
        this.fill = fill
        this.angle = manageround(angle)
        ellipsesPoint = Point(-dia/2, 0.0).rotate(Math.PI - this.angle)

        p1.addPoint(-dia/2,dia / 2)
        p1.addPoint(-dia/2,-dia / 2)
        p2.addPoint(-dia, 0.0)
        p2.addPoint(0.0, 0.0)

        p1.rotate(Math.PI - this.angle)
        p2.rotate(Math.PI - this.angle)
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic.apply(Position(ellipsesPoint.getX() - dia / 2, ellipsesPoint.getY() - dia / 2)).draw(Ellipse(dia, dia, false))

        graphic.draw(p1)
        graphic.draw(p2)
    }
}