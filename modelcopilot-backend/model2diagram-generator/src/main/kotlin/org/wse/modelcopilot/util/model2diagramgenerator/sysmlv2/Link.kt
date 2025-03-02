package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.ColorCounter
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.CubicCurve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.DotUtils

class Link(
    val color : Int = ColorCounter.get(),
    var node1: Node,
    var node2: Node, //todo node name
    val curves: MutableList<CubicCurve> = mutableListOf(),
    val extremity: ExtremityType,
    val startLabel: AtomicText = AtomicText(""),
    val middleLabel: AtomicText = AtomicText(""),
    val endLabel: AtomicText = AtomicText("")
) {
    fun appendLink(sb : StringBuilder) {
        sb.append(node1.id)
        sb.append("->")
        sb.append(node2.id)
        sb.append("[arrowtail=none, arrowhead=none, minlen=1,")
        sb.append("color=\"" + DotUtils.formatColor(color) + "\"")

        sb.append("];\n")
    }

    fun setCurve(mcPoint: MCPoint, mcPoint1: MCPoint, mcPoint2: MCPoint, mcPoint3: MCPoint) {
        curves.add(CubicCurve(listOf<MCPoint>(mcPoint, mcPoint1, mcPoint2, mcPoint3)))
    }

    fun add2Figure(figure: Figure, dimension: Dimension) {

    }

}