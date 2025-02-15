package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry

import java.awt.geom.AffineTransform
import java.awt.geom.Point2D
import kotlin.math.sqrt

/**
 * Point coordinates
 */

class MCPoint(var x: Double, var y: Double) {
    companion object {
        fun zero() : MCPoint {
            return MCPoint(0.0, 0.0)
        }
    }

    fun rotate(theta: Double) : MCPoint {
        if (theta == 0.0) return this
        return transform(AffineTransform.getRotateInstance(theta))
    }

    fun transform(rotate: AffineTransform): MCPoint {
        val tmp = Point2D.Double(x, y)
        rotate.transform(tmp, tmp)
        return MCPoint(tmp.x, tmp.y)
    }

    fun distanceTo(other: MCPoint): Double {
        val dx = other.x - this.x
        val dy = other.y - this.y
        return sqrt(dx * dx + dy * dy)
    }
}