package org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import java.awt.geom.AffineTransform

/**
 * A polygon shape defined by a list of points.
 *
 * @param points the list of points defining the polygon (default is empty).
 */
open class Polygon(val points: ArrayList<MCPoint> = arrayListOf()) : Shape() {

    /**
     * Adds a point to the polygon.
     */
    fun addPoint(point: MCPoint) {
        points.add(point)
    }

    /**
     * Adds a point to the polygon using x and y coordinates.
     */
    fun addPoint(x: Double, y: Double) {
        points.add(MCPoint(x, y))
    }

    /**
     * Rotates the polygon by the specified angle around the origin.
     */
    fun rotate(theta: Double) {
        if (theta == 0.0) return
        affine(AffineTransform.getRotateInstance(theta))
    }

    /**
     * Applies an affine transformation to all points of the polygon.
     */
    private fun affine(rotate: AffineTransform) {
        for (i in points.indices) points[i] = points[i].transform(rotate)
    }

    /**
     * Translates the polygon by the specified offsets in the x and y directions.
     */
    fun translate(dx: Double, dy: Double): Polygon {
        val result = Polygon()
        for (pt in points) result.addPoint(pt.x + dx, pt.y + dy)
        return result
    }

    override fun build() {}
}