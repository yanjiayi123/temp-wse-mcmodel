package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

open class Polygon(val points: ArrayList<MCPoint> = arrayListOf()) : Shape() {

    fun addPoint(point : MCPoint) {
        points.add(point)
    }

}