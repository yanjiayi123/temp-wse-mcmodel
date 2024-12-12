package org.wse.modelcopilot.util.model2diagramgenerator.geometry

import net.sourceforge.plantuml.klimt.geom.XPoint2D
import java.awt.geom.AffineTransform
import java.awt.geom.Point2D

class Point(x : Double, y : Double) {
    var x : Double
    var y : Double

    init {
        this.x = x
        this.y = y
    }

    fun transform(rotate: AffineTransform): Point {
        val tmp = Point2D.Double(x, y)
        rotate.transform(tmp, tmp)
        return Point(tmp.x, tmp.y)
    }
}