package org.wse.modelcopilot.util.model2diagramgenerator.notation

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OStroke
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import java.awt.Color
import kotlin.math.max

class PackageNotation(name: String, isImported : Boolean, nameInHeader : Boolean) : WithDimension {
    private val name : Text
    private var header = Polygon()
    private val headerMarginWidth = 4.0
    private val headerMarginHeight = 1.0
    private var body = Polygon()
    private var bodyWidth = 10.0
    private var bodyHeight = 10.0
    private val isImported : Boolean
    private val nameInHeader : Boolean

    init {
        this.name = Text(name, FontConfiguration.bold(14))
        this.isImported = isImported
        this.nameInHeader = nameInHeader
    }

    fun setBodyWidth(width : Double) {
        this.bodyWidth = width
    }

    fun setBodyHeight(height : Double) {
        this.bodyHeight = height
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val nameDimension = name.calculateDimension(stringBounder)
        val headerWidth = nameDimension.width + headerMarginWidth * 2
        val headerHeight = nameDimension.height + headerMarginWidth * 2
        return Dimension(maxOf(headerWidth, bodyWidth), headerHeight + bodyHeight)
    }

    fun buildNotation(stringBounder : StringBounder) {
        val nameDimension = name.calculateDimension(stringBounder)
        val headerWidth = nameDimension.width + headerMarginWidth * 2
        val headerHeight = nameDimension.height + headerMarginWidth * 2
        header.addPoint(0.0,0.0)
        header.addPoint(headerWidth, 0.0)
        header.addPoint(headerWidth, headerHeight)
        header.addPoint(0.0, headerHeight)
        header.addPoint(0.0, 0.0)

        bodyWidth = max(bodyWidth, headerHeight + 2.0)
        body.addPoint(0.0, 0.0)
        body.addPoint(bodyWidth, 0.0)
        body.addPoint(bodyWidth, bodyHeight)
        body.addPoint(0.0, bodyHeight)
        body.addPoint(0.0, 0.0)
    }

    override fun draw(graphic: Graphic) {
        buildNotation(graphic.getStringBounder())

        var graphic = graphic
        val color = OColor(Color(0,0,0))
        graphic = graphic.apply(color)

        val nameDimension = name.calculateDimension(graphic.getStringBounder())
        val headerHeight = nameDimension.height + headerMarginHeight

        graphic = graphic.apply(Position(0.0, -headerHeight))

        if(isImported) {
            graphic = graphic.apply(OStroke.defaultDotted())
        }

        graphic.draw(header)

        if(nameInHeader) {
            val headerTextPosition = Position(headerMarginWidth, headerMarginWidth)
            graphic.apply(headerTextPosition).draw(name)
        } else {
            // todo name in body
        }

        graphic.apply(Position(0.0, headerHeight)).draw(body)
    }
}