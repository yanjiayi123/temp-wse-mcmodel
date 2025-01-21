package org.wse.modelcopilot.util.model2diagramgenerator.geometry

import java.awt.geom.AffineTransform
import java.awt.geom.Point2D
import kotlin.math.sqrt

class Point(private var x: Double, private var y: Double) {
    fun rotate(theta: Double) : Point {
        if (theta == 0.0) return this
        return transform(AffineTransform.getRotateInstance(theta))
    }

    fun transform(rotate: AffineTransform): Point {
        val tmp = Point2D.Double(x, y)
        rotate.transform(tmp, tmp)
        return Point(tmp.x, tmp.y)
    }

    fun getX() : Double {
        return x
    }

    fun getY() : Double {
        return y
    }

    fun distanceTo(other: Point): Double {
        val dx = other.getX() - this.getX()
        val dy = other.getY() - this.getY()
        return sqrt(dx * dx + dy * dy)
    }

    fun delta(p : Point) {
        this.x  -= p.x
        this.y -= p.y
    }
}