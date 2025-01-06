package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import java.awt.geom.AffineTransform

class ReDefExtremity(fill : Boolean, p0 : Point, angle : Double): Extremity {
    private var polygon = Polygon()
    private var linePoints = ArrayList<Point>()
    private val fill: Boolean
    private val contact: Point
    private val angle : Double
    private val xWing = 12.0
    private val yAperture = 5.0

    init {
        this.angle = manageround(angle)
        this.fill = fill
        contact = Point(p0.getX(), p0.getY())

        polygon.addPoint(0.0, yAperture)
        polygon.addPoint(0.0, -yAperture)
        polygon.addPoint(xWing, 0.0)
        polygon.addPoint(0.0, yAperture)
        polygon.rotate(Math.PI - this.angle)
        polygon = polygon.translate(p0.getX(), p0.getY())

        linePoints.add(Point(-3.0, yAperture))
        linePoints.add(Point(-3.0, -yAperture))
        val rotate = AffineTransform.getRotateInstance(Math.PI - this.angle)
        for (i in linePoints.indices) linePoints.set(i, linePoints.get(i).transform(rotate))
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
        graphic.apply(linePoints[0].toPosition())
            .draw(Line(linePoints[1].getX() - linePoints[0].getX(), linePoints[1].getY() - linePoints[0].getY()))
    }
}
