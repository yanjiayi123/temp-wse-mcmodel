package org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry

import java.awt.geom.AffineTransform
import java.awt.geom.Point2D
import kotlin.math.sqrt

/**
 * Represents a point in 2D space with x and y coordinates.
 *
 * @param x The x-coordinate of the point.
 * @param y The y-coordinate of the point.
 */
class MCPoint(var x: Double, var y: Double) {
    companion object {
        /** A point with coordinates (0.0, 0.0). */
        val ZERO: MCPoint = MCPoint(0.0, 0.0)

        /** Returns a point with coordinates (0.0, 0.0). */
        fun zero(): MCPoint = MCPoint(0.0, 0.0)
    }

    /**
     * Rotates the point around the origin by the specified angle.
     *
     * @param theta The angle in radians.
     * @return A new [MCPoint] after rotation.
     */
    fun rotate(theta: Double): MCPoint {
        if (theta == 0.0) return this
        return transform(AffineTransform.getRotateInstance(theta))
    }

    /**
     * Transforms the point using the specified affine transformation.
     *
     * @param rotate The affine transformation to apply.
     * @return A new [MCPoint] after transformation.
     */
    fun transform(rotate: AffineTransform): MCPoint {
        val tmp = Point2D.Double(x, y)
        rotate.transform(tmp, tmp)
        return MCPoint(tmp.x, tmp.y)
    }

    /**
     * Calculates the Euclidean distance between this point and another point.
     *
     * @param other The other point.
     * @return The distance between the two points.
     */
    fun distanceTo(other: MCPoint): Double {
        val dx = other.x - this.x
        val dy = other.y - this.y
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Adds the specified values to the point's coordinates.
     *
     * @param x The value to add to the x-coordinate.
     * @param y The value to add to the y-coordinate.
     * @return This point after modification.
     */
    fun add(x: Double, y: Double): MCPoint {
        this.x += x
        this.y += y
        return this
    }
}