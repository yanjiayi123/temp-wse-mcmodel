package org.wse.modelcopilot.util.model2diagramgenerator.geometry

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import java.awt.geom.AffineTransform
import java.awt.geom.Point2D

class Point(x : Double, y : Double) {
    private var x : Double
    private var y : Double

    init {
        this.x = x
        this.y = y
    }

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

    fun toPosition() : Position {
        return Position(x,y)
    }

    fun delta(p : Point) {
        this.x  -= p.x
        this.y -= p.y
    }
}