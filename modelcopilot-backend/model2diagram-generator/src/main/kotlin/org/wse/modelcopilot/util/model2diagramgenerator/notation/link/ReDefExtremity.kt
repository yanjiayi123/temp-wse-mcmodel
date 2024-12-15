package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import kotlin.math.sqrt

class ReDefExtremity(fill : Boolean, p0 : Point, angle : Double): Extremity {
    private var polygon = Polygon()
    private val lineWithPosition : Pair<Line, Position>
    private val fill: Boolean
    private val contact: Point

    init {
        var angle = angle
        this.fill = fill
        contact = Point(p0.getX(), p0.getY())
        angle = manageround(angle)
        val xWing = 12
        val yAperture = 5
        angle = manageround(angle)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.addPoint(0.0, -yAperture.toDouble())
        polygon.addPoint(xWing.toDouble(), 0.0)
        polygon.addPoint(0.0, yAperture.toDouble())
        polygon.rotate(Math.PI - angle)
        polygon = polygon.translate(p0.getX(), p0.getY())

        lineWithPosition = buildLineWithPosition()
    }

    private fun buildLineWithPosition() : Pair<Line, Position> {
        var polygonPoints = polygon.points
        var p1 = polygonPoints[0]
        var p2 = polygonPoints[1]
        var p3 = polygonPoints[2]

        // 输入线段的两个端点坐标
        val x1 = p1.getX()
        val y1 = p1.getY() // 起点
        val x2 = p2.getX()
        val y2 = p2.getY() // 终点

        // 平移距离
        val distance = 3.0

        // 计算方向向量
        val dx = x2 - x1
        val dy = y2 - y1

        // 计算线段长度
        val length = sqrt(dx * dx + dy * dy)
        val ux = dx / length
        val uy = dy / length

        // 计算垂直方向的单位向量
        var vx = -uy
        var vy = ux

        val rx: Double = p3.getX() - (p1.getX() + p2.getX()) / 2
        val ry: Double = p3.getY() - (p1.getY() + p2.getY()) / 2

        if(rx * vx + ry * vy >= 0.0) {
            vx = -vx
            vy = -ux
        }

        // 计算平移后的新线段坐标（正方向平移）
        val x1Prime = x1 + vx * distance
        val y1Prime = y1 + vy * distance
        val x2Prime = x2 + vx * distance
        val y2Prime = y2 + vy * distance

        return Pair(Line(x2Prime-x1Prime, y2Prime-y1Prime), Position(x1Prime, y1Prime))
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(polygon)
        graphic.apply(lineWithPosition.second).draw(lineWithPosition.first)
    }
}
