package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import kotlin.math.sqrt

class RefExtremity (fill : Boolean, p0 : Point, angle : Double): Extremity {
    private var polygon = Polygon()
    private var ellipses = HashMap<Point, Ellipse>()
    private val dia = 2.5
    private val xWing = 12
    private val yAperture = 5
    private val fill: Boolean
    private val contact: Point

    init {
        var angle = angle
        this.fill = fill
        contact = Point(p0.getX(), p0.getY())
        angle = manageround(angle)
        angle = manageround(angle)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.addPoint(0.0, -yAperture.toDouble())
        polygon.addPoint(xWing.toDouble(), 0.0)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.rotate(Math.PI - angle)
        polygon = polygon.translate(p0.getX(), p0.getY())

        var ellipsePositions = getEllipsesPositions(polygon)
        ellipsePositions.forEach{element -> ellipses[element] = Ellipse(dia,dia,0.0,0.0) }
    }

    fun getEllipsesPositions(polygon: Polygon) :  ArrayList<Point> {
        var ellipsePositions = ArrayList<Point>()
        var polygonPoints = polygon.points
        var p1 = polygonPoints[0]
        var p2 = polygonPoints[1]
        var p3 = polygonPoints[2]


        // 计算线段的方向向量
        val dx: Double = p2.getX() - p1.getX()
        val dy: Double = p2.getY() - p1.getY()

        // 单位化方向向量
        val length = sqrt(dx * dx + dy * dy)
        val ux = dx / length
        val uy = dy / length

        // 垂直方向的单位向量（旋转90度）
        var vx = -uy
        var vy = vx

        val rx: Double = p3.getX() - (p1.getX() + p2.getX()) / 2
        val ry: Double = p3.getY() - (p1.getY() + p2.getY()) / 2

        if(rx * vx + ry * vy >= 0.0) {
            vx = -vx
            vy = -ux
        }


        var splitX: Double = p1.getX() + (p2.getX() - p1.getX()) / 4.0
        var splitY: Double = p1.getY() + (p2.getY() - p1.getY()) / 4.0

        // 计算垂直点的坐标
        var distance = 5.0
        var x1 = splitX + vx * distance
        var y1 = splitY + vy * distance

        ellipsePositions.add(Point(x1, y1))

        distance = 7.5
        var x2 = x1 + ux * distance
        var y2 = y1 + uy * distance

        ellipsePositions.add(Point(x2, y2))

        distance = 10.0
        x1 = splitX + vx * distance
        y1 = splitY + vy * distance

        ellipsePositions.add(Point(x1, y1))

        distance = 7.5
        x2 = x1 + ux * distance
        y2 = y1 + uy * distance

        ellipsePositions.add(Point(x2, y2))


        return ellipsePositions
    }



    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
        ellipses.forEach{(key, value) -> graphic.apply(Position(key.getX(), key.getY())).draw(value)}
    }
}