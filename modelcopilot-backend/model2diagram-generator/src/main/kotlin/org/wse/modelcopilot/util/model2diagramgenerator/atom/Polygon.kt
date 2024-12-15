package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import java.awt.geom.AffineTransform

class Polygon() : Shape{
    var points : ArrayList<Point>

    init{
        this.points = arrayListOf()
    }

    fun rotate(theta: Double) {
        if (theta == 0.0) return
        affine(AffineTransform.getRotateInstance(theta))
    }

    fun affine(rotate: AffineTransform) {
        for (i in points.indices) points.set(i, points.get(i).transform(rotate))
    }

    fun translate(dx: Double, dy: Double): Polygon {
        val result = Polygon()
        for (pt in points) result.addPoint(pt.getX() + dx, pt.getY() + dy)
        return result
    }

    fun addPoint(x: Double, y: Double) {
        points.add(Point(x,y))
    }

    fun getMyPoints(): ArrayList<Point> {
        return points
    }
}