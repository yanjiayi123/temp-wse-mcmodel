package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.CubicCurve
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Curve(cubicList : List<CubicCurve>): Shape {
    var cubicList : List<CubicCurve>

    init {
        this.cubicList = cubicList
    }

    constructor(start : Point, end : Point) : this(
        // 调用主构造函数所需的 cubicList
        ArrayList<CubicCurve>().apply {
            val oneThirdPoint = calculateDivisionPoint(
                start.getX(), start.getY(),
                end.getX(), end.getY(),
                1.0 / 3.0
            )
            val twoThirdPoint = calculateDivisionPoint(
                start.getX(), start.getY(),
                end.getX(), end.getY(),
                2.0 / 3.0
            )
            add(
                CubicCurve(
                    start.getX(), start.getY(),
                    oneThirdPoint.first, oneThirdPoint.second,
                    twoThirdPoint.first, twoThirdPoint.second,
                    end.getX(), end.getY()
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

    fun getMyCubicList(): List<CubicCurve> {
        return cubicList
    }

}