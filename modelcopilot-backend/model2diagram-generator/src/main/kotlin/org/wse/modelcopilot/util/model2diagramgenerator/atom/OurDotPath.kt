package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D
import net.sourceforge.plantuml.klimt.geom.XPoint2D
import net.sourceforge.plantuml.klimt.shape.DotPath

class OurDotPath(cubicList : List<XCubicCurve2D>): Shape {
    var cubicList : List<XCubicCurve2D>

    init {
        this.cubicList = cubicList
    }

    constructor(start : Pair<Double, Double>, end : Pair<Double, Double>) : this(
        // 调用主构造函数所需的 cubicList
        ArrayList<XCubicCurve2D>().apply {
            val oneThirdPoint = calculateDivisionPoint(
                start.first, start.second,
                end.first, end.second,
                1.0 / 3.0
            )
            val twoThirdPoint = calculateDivisionPoint(
                start.first, start.second,
                end.first, end.second,
                2.0 / 3.0
            )
            add(
                XCubicCurve2D(
                    start.first, start.second,
                    oneThirdPoint.first, oneThirdPoint.second,
                    twoThirdPoint.first, twoThirdPoint.second,
                    end.first, end.second
                )
            )
        }
    )

    companion object {
        fun calculateDivisionPoint(x1: Double, y1: Double, x2: Double, y2: Double, ratio: Double): Pair<Double, Double> {
            val x = x1 + (x2 - x1) * ratio
            val y = y1 + (y2 - y1) * ratio
            return Pair(x, y)
        }
    }


//    fun moveStartPoint(move: UTranslate) {
//        dotPath.moveStartPoint(move)
//    }
//
//    fun moveEndPoint(move: UTranslate) {
//        dotPath.moveEndPoint(move)
//    }
//
//    fun getEndPoint(): XPoint2D {
//        return dotPath.endPoint
//    }
//
//    fun getStartPoint(): XPoint2D {
//        return dotPath.startPoint
//    }

    fun getMyCubicList(): List<XCubicCurve2D> {
        return cubicList
    }

}