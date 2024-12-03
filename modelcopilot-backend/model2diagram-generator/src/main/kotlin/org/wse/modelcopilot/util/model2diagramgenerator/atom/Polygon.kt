package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UPolygon

class Polygon(points : List<Pair<Double, Double>>) : Shape{
    var uPolygon : UPolygon

    init {
        uPolygon = UPolygon()
        for(pair in points) {
            uPolygon.addPoint(pair.first, pair.second)
        }
    }

    override fun getShape(): UShape {
        return uPolygon
    }
}