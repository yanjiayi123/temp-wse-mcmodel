package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import java.lang.Math.PI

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
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.addPoint(0.0, -yAperture.toDouble())
        polygon.addPoint(xWing.toDouble(), 0.0)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.rotate(PI - this.angle)
        polygon = polygon.translate(p0.getX(), p0.getY())

        ellipsesPoint.add(Point(-(dia + 2.0), 0.5 - yAperture))
        ellipsesPoint.add(Point(-(dia * 2 + 4.0), 0.5 - yAperture))
        ellipsesPoint.add(Point(-(dia + 2.0), 3.5))
        ellipsesPoint.add(Point(-(dia * 2 + 4.0), 3.5))
    }


    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
        var point = Ellipse(dia, dia).rotate(kotlin.math.PI - angle)
        ellipsesPoint.forEach{o -> graphic.apply(o.rotate(PI - angle).toPosition())
            .apply(Position(point.getX(), -point.getY())).draw(Ellipse(dia, dia))
        }
    }
}