package org.wse.modelcopilot.util.model2diagramgenerator.geometry

import java.awt.geom.AffineTransform
import java.awt.geom.Point2D

class Point(x : Double, y : Double) {
    private var x : Double
    private var y : Double

    init {
        this.x = x
        this.y = y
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
}