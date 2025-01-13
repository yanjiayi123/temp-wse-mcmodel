package org.wse.modelcopilot.util.model2diagramgenerator.notation

import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.ColorCounter
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType.*
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.utils.DotUtils

class Node(image : EntityImage, stringBounder: StringBounder) {
    private var UID : String
    private var color : Int
    var image : EntityImage
    private var dimension : Dimension? = null

    private var stringBounder : StringBounder
    private val shapeType : ShapeType

    private var xPosition = 0.0
    private var yPosition = 0.0

    init {
        this.image = image
        this.shapeType = image.getShapeType()
        this.stringBounder = stringBounder
        this.color = ColorCounter.get()
        this.UID = String.format("node%04d", color)
    }

    fun calculateDimension() {
        if(dimension != null) {
            return
        }
        this.dimension = image.calculateDimension(stringBounder)
    }

    fun moveDelta(deltaX: Double, deltaY: Double) {
        this.xPosition += deltaX
        this.yPosition += deltaY
    }

    fun setDimension(dimension: Dimension) {
        this.dimension = dimension
    }

    fun getUID() : String {
        return UID
    }

    fun getPosition() : Position {
        return Position(xPosition, yPosition)
    }

    fun draw(graphic: Graphic) {
        image.draw(graphic)
    }

    fun appendShape(sb: StringBuilder) {
        sb.append(UID)
        sb.append(" [")
        appendShapeInternal(sb)
        sb.append(",")
        sb.append("label=\"\"")
        sb.append(",")
        sb.append("width=" + DotUtils.pixelToInches(dimension!!.width))
        sb.append(",")
        sb.append("height=" + DotUtils.pixelToInches(dimension!!.height))
        sb.append(",")
        sb.append("color=\"" + DotUtils.formatColor(color) + "\"")
        sb.append("];")
        sb.append("\n")
    }

    private fun appendShapeInternal(sb: StringBuilder) {
        when(shapeType) {
            RECTANGLE -> {
                sb.append("shape=rect")
            }
            CIRCLE -> {
                sb.append("shape=circle")
            }
        }
    }
}