package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry

import java.awt.geom.AffineTransform
import java.awt.geom.Point2D
import kotlin.math.sqrt

/**
 * Represents a point in 2D space with x and y coordinates.
 *
 * @param x the x-coordinate of the point.
 * @param y the y-coordinate of the point.
 */
class MCPoint(var x: Double, var y: Double) {
    companion object {
        val ZERO: MCPoint = MCPoint(0.0, 0.0)

        /**
         * Returns a point with coordinates (0.0, 0.0).
         */
        fun zero(): MCPoint {
            return MCPoint(0.0, 0.0)
        }
    }

    /**
     * Rotates the point around the origin by the specified angle.
     */
    fun rotate(theta: Double): MCPoint {
        if (theta == 0.0) return this
        return transform(AffineTransform.getRotateInstance(theta))
    }

    /**
     * Transforms the point using the specified affine transformation.
     */
    fun transform(rotate: AffineTransform): MCPoint {
        val tmp = Point2D.Double(x, y)
        rotate.transform(tmp, tmp)
        return MCPoint(tmp.x, tmp.y)
    }

    /**
     * Calculates the Euclidean distance between this point and another point.
     */
    fun distanceTo(other: MCPoint): Double {
        val dx = other.x - this.x
        val dy = other.y - this.y
        return sqrt(dx * dx + dy * dy)
    }

    fun add(x : Double, y : Double) : MCPoint{
        this.x += x
        this.y += y
        return this
    }
}