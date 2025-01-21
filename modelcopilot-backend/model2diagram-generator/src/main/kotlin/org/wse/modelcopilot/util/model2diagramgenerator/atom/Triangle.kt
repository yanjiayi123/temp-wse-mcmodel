package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Triangle(base: Double,
               height: Double,
               private var style: Style? = null,
               private var dimension: Dimension? = null,
               override var layer: Int,
               override var startingPoint: Point? = null,
               override var visible: Boolean) : Polygon(layer = layer, visible = visible) {
    init {
        if (base <= 0 || height <= 0) {
            throw IllegalArgumentException("Base and height must be positive numbers.")
        }

        // 底边中点为原点
        val halfBase = base / 2
        addPoint(-halfBase, 0.0) // 底边左端点
        addPoint(halfBase, 0.0)  // 底边右端点
        addPoint(0.0, height)    // 顶点
    }

    override fun translate(dx: Double, dy: Double): Triangle {
        val translatedPoints = ArrayList(getPoints().map { Point(it.getX() + dx, it.getY() + dy) })
        return fromPoints(translatedPoints,layer,visible)
    }

    companion object {
        fun fromPoints(points: List<Point>,layer: Int,visible: Boolean): Triangle {
            require(points.size == 3) { "A triangle must have exactly 3 points." }
            val triangle = Triangle(0.0, 0.0, layer = layer, visible = visible)
            points.forEach { triangle.addPoint(it.getX(), it.getY()) }
            return triangle
        }
    }
}