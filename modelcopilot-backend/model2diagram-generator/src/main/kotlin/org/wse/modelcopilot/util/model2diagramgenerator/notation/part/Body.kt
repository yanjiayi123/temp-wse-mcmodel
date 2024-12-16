package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.util.ArrayList

class Body(body: ArrayList<String>) : withDimension{
    private var body: ArrayList<Text>

    private var width : Double = 0.0
    private var ypos : Double = 0.0

    init{
        this.body = arrayListOf()
        for (str in body) {
            this.body.add(Text(str, FontConfiguration.default(14)))
        }
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension{
        var width = 0.0
        var height = 10.0
        for(i in this.body) {
            width = Math.max(width,i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val x = 4.0
        var y = stringBounder.calculateDimension(this.body[0].getFont(), this.body[0].toString()).height -
                stringBounder.getDescent(this.body[0].getFont(),this.body[0].toString())
        y /= 2
        var bodyWidth = 0.0
        for(i in this.body) {
            bodyWidth = Math.max(bodyWidth,i.calculateDimension(stringBounder).width)
        }
        for(i in this.body) {
            i.draw(graphic.apply(Position(x,y + ypos)))
            y += stringBounder.calculateDimension(i.getFont(), i.toString()).height
        }
    }

    private fun setWidth(width: Double) {
        this.width = width
    }

    private fun setYPos(ypos: Double) {
        this.ypos = ypos
    }

    fun draw(graphic : Graphic, width: Double, ypos: Double) {
        setWidth(width)
        setYPos(ypos)
        draw(graphic)
    }
}