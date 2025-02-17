package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * Polygons, which are drawn in order according to the points given in the coordinate list of points
 */
open class Polygon(val points: ArrayList<MCPoint> = arrayListOf()) : Shape() {

    fun addPoint(point : MCPoint) {
        points.add(point)
    }

}