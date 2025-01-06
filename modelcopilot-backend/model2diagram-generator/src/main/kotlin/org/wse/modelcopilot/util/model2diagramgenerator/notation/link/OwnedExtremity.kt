package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import kotlin.math.PI

class OwnedExtremity(fill : Boolean, angle : Double): Extremity {
    private var ellipse : Ellipse
    private var p1 = Polygon()
    private var p2 = Polygon()
    private val fill: Boolean
    private val dia = 10.0
    private val angle : Double

    init {
        this.fill = fill
        this.angle = manageround(angle)
        ellipse = Ellipse(dia,dia,false)

        p1.addPoint(-0.5,0.0)
        p1.addPoint(dia  - 0.5,0.0)
        p2.addPoint(dia/ 2 - 0.5, dia / 2)
        p2.addPoint(dia/ 2 - 0.5, -dia / 2)

        p1.rotate(Math.PI - this.angle)
        p2.rotate(Math.PI - this.angle)
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        var point = ellipse.rotate(PI - angle)
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.apply(Position(point.getX(), -point.getY())).draw(ellipse)

        graphic.draw(p1)
        graphic.draw(p2)
    }
}