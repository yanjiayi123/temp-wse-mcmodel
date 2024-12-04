package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UPolygon

class Polygon() : Shape{
    var points : ArrayList<Pair<Double, Double>>

//    constructor() {
//        uPolygon = UPolygon()
//    }

    init{
        this.points = arrayListOf()
    }
//    constructor (points : List<Pair<Double, Double>>) {
//        uPolygon = UPolygon()
//        for(pair in points) {
//            uPolygon.addPoint(pair.first, pair.second)
//        }
//    }


    fun addPoint(d: Double, d1: Double) {
        points.add(d to d1)
    }

    //todo
//    fun rotate(d: Double) {
//        uPolygon.rotate(d)
//    }

//    fun translate(x: Double, y: Double): Polygon {
//        uPolygon = uPolygon.translate(x,y)
//        return this
//    }

    fun getMyPoints(): ArrayList<Pair<Double, Double>> {
        return points
    }
}