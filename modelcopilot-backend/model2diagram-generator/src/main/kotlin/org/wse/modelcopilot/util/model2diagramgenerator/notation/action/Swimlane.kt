package org.wse.modelcopilot.util.model2diagramgenerator.notation.action

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OStroke
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color

class Swimlane(name : String,width : Double, height : Double, oColor : OColor) : WithDimension {
    private val width : Double
    private val height : Double
    private val oColor : OColor
    private val name : Text

    init {
        this.width = width
        this.height = height
        this.oColor = oColor
        this.name = Text(name, FontConfiguration.default(18))
    }
    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(width.coerceAtLeast(name.calculateDimension(stringBounder).width),height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder).add(6.0,0.0)
        val background = Rectangle(dimTotal.width,height,0.0)
        graphic.apply(oColor.back()).draw(background)
        val line = Line(0.0,dimTotal.height)
        val stroke = OStroke(0.0,0.0,1.5)
        val lineColor = OColor(Color.BLACK)
        graphic.apply(lineColor).apply(stroke).draw(line)
        graphic.apply(lineColor).apply(stroke).apply(Position(dimTotal.width,0.0)).draw(line)

        val nameDim = name.calculateDimension(stringBounder)
        val suppWith = 0.0.coerceAtLeast(dimTotal.width - nameDim.width)
        val xExpression = suppWith / 2
        name.draw(graphic.apply(Position(xExpression, 3.0)))
    }
}