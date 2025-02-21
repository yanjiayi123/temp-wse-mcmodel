package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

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
     * Using x and y to add a point.
     */
    fun addPoint(x : Double, y : Double) {
        points.add(MCPoint(x, y))
    }
}