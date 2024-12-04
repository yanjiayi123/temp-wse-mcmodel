package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UPolygon

class Polygon(points : List<Pair<Double, Double>>) : Shape{
    var points : List<Pair<Double, Double>>

    init {
        this.points = points
    }

    fun getMyPoints(): List<Pair<Double, Double>> {
        return points
    }
}