package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import net.sourceforge.plantuml.klimt.geom.XPoint2D
import org.wse.modelcopilot.util.model2diagramgenerator.Main
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic

class TriangleExtremity (fill : Boolean, p0 : XPoint2D, angle : Double): Extremity {
    private var polygon = Polygon()
    private val fill: Boolean
    private val contact: XPoint2D

    init {
        var angle = angle
        this.fill = fill
        contact = XPoint2D(p0.getX(), p0.getY())
        angle = manageround(angle)
        val xWing = 10
        val yAperture = 4
        angle = manageround(angle)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.addPoint(0.0, -yAperture.toDouble())
        polygon.addPoint(xWing.toDouble(), 0.0)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.rotate(Math.PI - angle)
        polygon = polygon.translate(p0.getX(), p0.getY())
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
    }
}
