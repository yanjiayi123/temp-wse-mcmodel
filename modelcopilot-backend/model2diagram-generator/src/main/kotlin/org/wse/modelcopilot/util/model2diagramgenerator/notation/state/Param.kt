package org.wse.modelcopilot.util.model2diagramgenerator.notation.state

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color
import java.awt.geom.Point2D

class Param(text : String,location: Int) : WithDimension {
    private val width = 12.0
    private val height = 12.0
    private var text : Text
    private var location : Int//1:top,2:bottom,3:left,4:right

    init {
        this.text = Text(text, FontConfiguration.default(14))
        this.location = location
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val textDim = text.calculateDimension(stringBounder)
        return when(location) {
            1 or 2 -> Dimension(width.coerceAtLeast(textDim.width), height + textDim.height)
            else -> Dimension(width + textDim.width, height.coerceAtLeast(textDim.height))
        }
    }

    override fun draw(graphic: Graphic) {
        //Position用来确定正方形左上角坐标
        val stringBounder: StringBounder = graphic.getStringBounder()
        val rect = Rectangle(width, height,0.0)
        val lineColor = OColor(Color.BLACK)
        graphic.apply(lineColor).draw(rect)
        val textDim = text.calculateDimension(stringBounder)
        val descent = stringBounder.getDescent(text.getFont(),text.toString())
        val xText: Double
        val yText: Double

        when (location) {
            1 ->{
                xText = 6.0 - textDim.width/2
                yText = -textDim.height
                graphic.apply(Position(xText, yText)).draw(text)
            }
            2 ->{
                xText = 6.0 - textDim.width/2
                yText = 12.0 + textDim.height
                graphic.apply(Position(xText, yText)).draw(text)
            }
            3 -> {
                xText = -textDim.width - 6.0
                yText = 7.5 - textDim.height/2 + descent
                graphic.apply(Position(xText, yText)).draw(text)
            }

            4 -> {
                xText = 18.0
                yText = 7.5 - textDim.height/2 + descent
                graphic.apply(Position(xText, yText)).draw(text)
            }
        }
    }
}