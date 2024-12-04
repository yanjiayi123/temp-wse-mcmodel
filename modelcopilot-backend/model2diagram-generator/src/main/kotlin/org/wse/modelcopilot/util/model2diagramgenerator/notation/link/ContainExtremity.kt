package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import net.sourceforge.plantuml.klimt.color.HColors
import net.sourceforge.plantuml.klimt.geom.XPoint2D
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic

class ContainExtremity (fill : Boolean, p0 : XPoint2D, angle : Double): org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Extremity {
    private var polygon = Polygon()
    private val fill: Boolean
    private val contact: XPoint2D

    init {
        var angle = angle
        this.fill = fill
        contact = XPoint2D(p0.getX(), p0.getY())
        angle = manageround(angle)
        polygon.addPoint(0.0, 0.0)
        val xWing = 6
        val yAperture = 4
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint((-xWing * 2).toDouble(), 0.0)
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)
        //todo
//        polygon.rotate(angle + Math.PI / 2)
//        polygon = polygon.translate(p0.getX(), p0.getY())
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(HColors.changeBack(graphic.getUg())) else graphic.apply(HColors.none().bg())
        graphic.draw(polygon)
    }
}
