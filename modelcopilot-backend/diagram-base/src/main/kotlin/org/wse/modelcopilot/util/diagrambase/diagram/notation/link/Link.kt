package org.wse.modelcopilot.util.diagrambase.diagram.notation.link

import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.CubicCurve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Curve
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity.*
import java.lang.Math.PI
import java.lang.Math.atan2

class Link(val start: GraphicalElement, val end: GraphicalElement, val extremityType: ExtremityType): CompositeGraphicalElement() {
    var curve : Curve? = null
    var extremity : Extremity? = null
    var extremityStartingPoint = MCPoint.ZERO

    var node1Port : MCPoint? = null
    var node2Port : MCPoint? = null

    fun setCurve(p0 : MCPoint, p1 : MCPoint, p2 : MCPoint, p3 : MCPoint) {
        curve = Curve(mutableListOf(CubicCurve(mutableListOf(p0,p1,p2,p3))))
        setPort(p3, p0, p1)
    }

    fun setPort(p0 : MCPoint, p1 : MCPoint, p2 : MCPoint) {
        var angle = calculateAngleInPi(p0.x, p0.y, p2.x, p2.y)

        val length = 12.0

        val x = length * Math.cos(angle)
        val y = length * Math.sin(angle)

        extremityStartingPoint = MCPoint(p0.x, p0.y)
        node1Port = p0
        node2Port = p1

        setExtremity(angle)

        extremity!!.startingPoint = extremityStartingPoint
    }

    fun setExtremity(angle : Double) {
        extremity = when(extremityType) {
            ExtremityType.NONCOMPOSITE -> DiamondExtremity(false, angle)
            ExtremityType.COMPOSITE -> DiamondExtremity(true, angle)
            ExtremityType.SUBCLASSIFICATION -> TriangleExtremity(angle)
            ExtremityType.DEFINITION -> DefExtremity(angle)
            ExtremityType.REF_SUBSETTING -> RefExtremity(angle)
            ExtremityType.REDEFINITION -> ReDefExtremity(angle)
            ExtremityType.UNOWNED ->  UnownedExtremity(angle)
            ExtremityType.OWNED -> OwnedExtremity(angle)
            else -> DiamondExtremity(true, angle)
        }
    }

    fun calculateAngleInPi(x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val deltaX = x2 - x1
        val deltaY = y2 - y1
        var angleInRadians = atan2(deltaY, deltaX) // atan2 计算角度（弧度）
        angleInRadians = -angleInRadians
        return if (angleInRadians >= 0) angleInRadians else angleInRadians + 2 * PI // 确保弧度在 [0, 2π) 范围
    }

    override fun build() {
        elements.add(curve!!)
        elements.add(extremity!!)
    }
}