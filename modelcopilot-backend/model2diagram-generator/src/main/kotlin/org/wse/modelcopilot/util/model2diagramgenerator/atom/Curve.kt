package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.CubicCurve
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Curve(
    private var cubicList: List<CubicCurve>,
    override var startingPoint: Point?=null,
    override var layer: Int,
    override var visible: Boolean
): AtomicGraphicalElement() {
    constructor(start : Point, end : Point,layer: Int,visible: Boolean) : this(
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
        ,layer=layer,visible=visible
    )

    companion object {
        fun calculateDivisionPoint(x1: Double, y1: Double, x2: Double, y2: Double, ratio: Double): Pair<Double, Double> {
            val x = x1 + (x2 - x1) * ratio
            val y = y1 + (y2 - y1) * ratio
            return Pair(x, y)
        }
    }

    fun getCubicList(): List<CubicCurve> {
        return cubicList
    }

    override fun getStartingPoint(): Point? {
        return startingPoint
    }

    override fun getLayer(): Int {
        return layer
    }

    override fun getVisible(): Boolean {
        return visible
    }

    override fun setStartingPoint(point: Point) {
        this.startingPoint = point
    }

    override fun setVisible(visible: Boolean) {
        this.visible = visible
    }

    override fun setLayer(layer: Int) {
        this.layer = layer
    }

}