package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.ColorCounter
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ShapeType
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.DotUtils

class Node(
    val color : Int = ColorCounter.get(),
    val id: String = String.format("node%04d", color), //todo 定义清晰
    val graphicalElement: GraphicalElement,
    val shape : ShapeType = ShapeType.RECTANGLE,
    val children: MutableList<Node> = mutableListOf(),
    val links: MutableList<Link> = mutableListOf()
) {
    fun addChild(child: Node) = children.add(child)
    fun addLink(link: Link) = links.add(link)

    fun findNode(targetColor: String): Node? {
        return if (id == targetColor) this
        else children.firstNotNullOfOrNull { it.findNode(targetColor) }
    }

    fun findLink(targetColor: Int): Link? {
        return links.find { it.color == targetColor }
    }

    fun appendShape(sb: StringBuilder) {
        sb.append(id)
        sb.append(" [")
        appendShapeInternal(sb)
        sb.append(",")
        sb.append("label=\"\"")
        sb.append(",")
        sb.append("width=" + DotUtils.pixelToInches(graphicalElement.dimension.width))
        sb.append(",")
        sb.append("height=" + DotUtils.pixelToInches(graphicalElement.dimension.height))
        sb.append(",")
        sb.append("color=\"" + DotUtils.formatColor(color) + "\"")
        sb.append("];")
        sb.append("\n")
    }

    private fun appendShapeInternal(sb: StringBuilder) {
        when(shape) {
            ShapeType.RECTANGLE -> {
                sb.append("shape=rect")
            }
            ShapeType.CIRCLE -> {
                sb.append("shape=circle")
            }
        }
    }

    fun moveDelta(x : Double, y : Double) {
        graphicalElement.startingPoint.x += x
        graphicalElement.startingPoint.y += y
    }
}
