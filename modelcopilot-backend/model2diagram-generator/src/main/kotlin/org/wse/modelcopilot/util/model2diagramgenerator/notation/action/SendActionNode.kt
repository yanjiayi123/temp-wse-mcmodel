package org.wse.modelcopilot.util.model2diagramgenerator.notation.action

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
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

class SendActionNode(name : String ?= null,texts : ArrayList<String>) : WithDimension {
    private var name : Text?= null
    private val expressions: ArrayList<Text>
    private val sendPolygon : Polygon

    init{
        if (name != null){
            this.name = Text(name, FontConfiguration.default())
        }
        this.expressions = ArrayList()
        for (text in texts){
            this.expressions.add(Text(text, FontConfiguration.default()))
        }
        sendPolygon = Polygon()
        sendPolygon.addPoint(0.0,0.0)
        sendPolygon.addPoint(30.0,0.0)
        sendPolygon.addPoint(37.5,7.5)
        sendPolygon.addPoint(30.0,15.0)
        sendPolygon.addPoint(0.0,15.0)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        var width: Double
        var height: Double
        if (name != null){
            width = (12.5 + 37.5 + 10.0 + name!!.calculateDimension(stringBounder).width / 2.0) * 2
            height = 30.0.coerceAtLeast(name!!.calculateDimension(stringBounder).width)
        }
        else{
            width = (12.5 + 37.5 + 10.0 ) * 2
            height = 30.0
        }
        for (expression in expressions){
            width = width.coerceAtLeast(expression.calculateDimension(stringBounder).width)
            height += expression.calculateDimension(stringBounder).height
        }

        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder).add(6.0,0.0)
        val border = Rectangle(dimTotal.width,dimTotal.height,25.0)
        val oColor = OColor(Color(0,0,0))
        graphic.apply(oColor).draw(border)

        graphic.apply(oColor).apply(oColor.back()).apply(Position(12.5,3.0)).draw(sendPolygon)
        var yExpression = 30.0
        if(name != null){
            val nameDim = name!!.calculateDimension(stringBounder)
            val suppWith = 0.0.coerceAtLeast(dimTotal.width - nameDim.width)
            val xName = suppWith / 2
            val yName = 7.5
            name!!.draw(graphic.apply(Position(xName, yName)))
            yExpression = yExpression.coerceAtLeast(nameDim.height)
        }


        for(expression in expressions){
            val expressionDim = expression.calculateDimension(stringBounder)
            val suppWith = 0.0.coerceAtLeast(dimTotal.width - expressionDim.width)
            val xExpression = suppWith / 2
            expression.draw(graphic.apply(Position(xExpression, yExpression)))
            yExpression += stringBounder.calculateDimension(expression.getFont(), expression.toString()).height
        }
    }
}