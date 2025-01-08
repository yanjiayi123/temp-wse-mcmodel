package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class RefExtremity (fill : Boolean, p0 : Point, angle : Double): Extremity {
    private var polygon = Polygon()
    private var ellipsesPoint = ArrayList<Point>()
    private val dia = 2.5
    private val xWing = 12
    private val yAperture = 5
    private val fill: Boolean
    private val contact: Point
    private val angle : Double

    init {
        this.angle = manageround(angle)
        this.fill = fill
        contact = Point(p0.getX(), p0.getY())
        polygon.addPoint(0.0, 0.0)
        polygon.addPoint(-xWing.toDouble(), yAperture.toDouble())
        polygon.addPoint(-xWing.toDouble(), -yAperture.toDouble())
        polygon.addPoint(0.0, 0.0)
        polygon.rotate(Math.PI - this.angle)
        polygon = polygon.translate(p0.getX(), p0.getY())

        ellipsesPoint.add(Point(-(dia + 2.0 + xWing.toDouble()), -(4.0)).rotate(Math.PI - this.angle))
        ellipsesPoint.add(Point(-(dia + 2.0 + xWing.toDouble()), (4.0)).rotate(Math.PI - this.angle))
        ellipsesPoint.add(Point(-(dia * 2 + 4.0 + xWing.toDouble()), -(4.0)).rotate(Math.PI - this.angle))
        ellipsesPoint.add(Point(-(dia * 2 + 4.0 + xWing.toDouble()), (4.0)).rotate(Math.PI - this.angle))
    }


    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
        ellipsesPoint.forEach{o -> graphic.apply(Position(o.getX() - 1.25, o.getY() - 1.25)).draw(Ellipse(dia, dia))}
    }
}