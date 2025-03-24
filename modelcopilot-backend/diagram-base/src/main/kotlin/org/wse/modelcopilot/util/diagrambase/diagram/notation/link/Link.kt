package org.wse.modelcopilot.util.diagrambase.diagram.notation.link

import org.wse.modelcopilot.util.diagrambase.diagram.ColorCounter
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Curve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity.*
import java.lang.Math.PI
import java.lang.Math.atan2

/**
 * Represents a link between two graphical elements with a curve and an extremity.
 *
 * @param start The starting graphical element.
 * @param end The ending graphical element.
 * @param extremityType The type of extremity to use at the end of the link.
 */
class Link(val start: GraphicalElement, val end: GraphicalElement, val extremityType: ExtremityType) : CompositeGraphicalElement() {
    var curve: Curve? = null
    var extremity: Extremity? = null
    var extremityStartingPoint = MCPoint.ZERO

    var node1Port: MCPoint? = null
    var node2Port: MCPoint? = null

    var labelText : AtomicText? = null
    var labelTextColor : Int = 0
    var startText : AtomicText? = null
    var startTextColor : Int = 0
    var endText : AtomicText? = null
    var endTextColor : Int = 0

    constructor(start: GraphicalElement, end: GraphicalElement, extremityType: ExtremityType,
        labelText: AtomicText?=null, startText: AtomicText?=null, endText: AtomicText?=null) : this(start, end, extremityType) {
        this.labelText = labelText
        this.labelTextColor = ColorCounter.get()
        this.startText = startText
        this.startTextColor = ColorCounter.get()
        this.endText = endText
        this.endTextColor = ColorCounter.get()
    }

    /**
     * Sets the curve for the link using four control points.
     */
    fun setCurveAndExtremity(curve: Curve) {
        this.curve = curve
        setPort(curve.cubicList.last().list[3],
            curve.cubicList.last().list[0],
            curve.cubicList.last().list[2])
    }

    /**
     * Sets the port positions and calculates the extremity angle.
     *
     * @param p0 The starting point of the curve.
     * @param p1 The first control point.
     * @param p2 The second control point.
     */
    fun setPort(p0: MCPoint, p1: MCPoint, p2: MCPoint) {
        val angle = calculateAngleInPi(p0.x, p0.y, p2.x, p2.y)

        extremityStartingPoint = MCPoint(p0.x, p0.y)
        node1Port = p0
        node2Port = p1

        setExtremity(angle)
        extremity!!.startingPoint = extremityStartingPoint
    }

    /**
     * Sets the extremity based on the specified angle and extremity type.
     *
     * @param angle The angle at which the extremity is oriented.
     */
    fun setExtremity(angle: Double) {
        extremity = when (extremityType) {
            ExtremityType.Diamond -> DiamondExtremity(false, angle)
            ExtremityType.SolidDiamond -> DiamondExtremity(true, angle)
            ExtremityType.Triangle -> TriangleExtremity(angle)
            ExtremityType.TriangleWithTwoPoints -> TriangleWithTwoPointsExtremity(angle)
            ExtremityType.TriangleWithFourPoints -> TriangleWithFourPointsExtremity(angle)
            ExtremityType.TriangleWithLine -> TriangleWithLineExtremity(angle)
            ExtremityType.Circle -> CircleExtremity(angle)
            ExtremityType.CircleWithCross -> CircleWithCrossExtremity(angle)
            ExtremityType.Arrow -> ArrowExtremity(angle)
            else -> DiamondExtremity(true, angle)
        }
    }

    /**
     * Calculates the angle between two points in radians.
     *
     * @param x1 The x-coordinate of the first point.
     * @param y1 The y-coordinate of the first point.
     * @param x2 The x-coordinate of the second point.
     * @param y2 The y-coordinate of the second point.
     * @return The angle in radians, normalized to [0, 2π).
     */
    fun calculateAngleInPi(x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val deltaX = x2 - x1
        val deltaY = y2 - y1
        var angleInRadians = atan2(deltaY, deltaX)
        angleInRadians = -angleInRadians
        return if (angleInRadians >= 0) angleInRadians else angleInRadians + 2 * PI
    }

    /**
     * Builds the link by adding the curve and extremity to the elements list.
     */
    override fun build() {
        elements.add(curve!!)
        elements.add(extremity!!)
        if(labelText != null) {
            elements.add(labelText!!)
        }
        if(startText != null) {
            elements.add(startText!!)
        }
        if(endText != null) {
            elements.add(endText!!)
        }
    }
}