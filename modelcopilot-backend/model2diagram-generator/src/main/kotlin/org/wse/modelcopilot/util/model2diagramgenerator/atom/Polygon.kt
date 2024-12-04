package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UPolygon

class Polygon : Shape{
    var uPolygon : UPolygon

    constructor() {
        uPolygon = UPolygon()
    }

    constructor (points : List<Pair<Double, Double>>) {
        uPolygon = UPolygon()
        for(pair in points) {
            uPolygon.addPoint(pair.first, pair.second)
        }
    }

    override fun getShape(): UShape {
        return uPolygon
    }

    fun addPoint(d: Double, d1: Double) {
        uPolygon.addPoint(d, d1)
    }

    fun rotate(d: Double) {
        uPolygon.rotate(d)
    }

    fun translate(x: Double, y: Double): Polygon {
        uPolygon = uPolygon.translate(x,y)
        return this
    }
}