package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Diamond(
    diagonal1: Double,
    diagonal2: Double,
    private var style: Style? = null,
    private var dimension: Dimension? = null,
    override var layer: Int,
    override var startingPoint: Point? = null,
    override var visible: Boolean) : Polygon(layer = layer, visible = visible) {
    init {
        if (diagonal1 <= 0 || diagonal2 <= 0) {
            throw IllegalArgumentException("Diagonals must be positive numbers.")
        }

        // 中心点为 (0, 0)，计算四个顶点
        val halfD1 = diagonal1 / 2
        val halfD2 = diagonal2 / 2

        addPoint(-halfD1, 0.0)  // 左顶点
        addPoint(halfD1, 0.0)   // 右顶点
        addPoint(0.0, halfD2)   // 上顶点
        addPoint(0.0, -halfD2)  // 下顶点
    }

    override fun translate(dx: Double, dy: Double): Diamond {
        // 平移后的点列表
        val translatedPoints = getPoints().map { Point(it.getX() + dx, it.getY() + dy) }

        // 使用辅助构造函数生成新的菱形
        return fromPoints(translatedPoints,layer,visible)
    }

    companion object {
        fun fromPoints(points: List<Point>,layer: Int,visible: Boolean): Diamond {
            require(points.size == 4) { "A rhombus must have exactly 4 points." }

            // 计算对角线的长度
            val d1 = points[0].distanceTo(points[1])
            val d2 = points[2].distanceTo(points[3])

            return Diamond(d1, d2, layer = layer, visible = visible).apply {
                points.forEach { addPoint(it.getX(), it.getY()) }
            }
        }
    }
}