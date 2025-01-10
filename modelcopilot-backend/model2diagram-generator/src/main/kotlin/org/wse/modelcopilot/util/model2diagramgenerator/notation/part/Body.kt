package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage.CompartmentLine
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color
import java.util.ArrayList

class Body(compartmentName: String, attributes: ArrayList<String>) : WithDimension{
    private var compartmentName : Text ?= null
    var compartmentString : String
    private var attributes : ArrayList<Text>

    private var width : Double = 0.0
    private var ypos : Double = 0.0

    init{
        this.compartmentString = compartmentName
        this.compartmentName = Text(compartmentName, FontConfiguration.stereo(12))
        this.attributes = arrayListOf()
        for (str in attributes) {
            this.attributes.add(Text(str, FontConfiguration.default(14)))
        }
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension{
        var width = 0.0
        var height = 0.0
        if (compartmentName != null){
            width = compartmentName!!.calculateDimension(stringBounder).width
            height = compartmentName!!.calculateDimension(stringBounder).height
        }
        for(i in this.attributes) {
            width = width.coerceAtLeast(i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val oColor = OColor(Color(0,0,0))
        if (compartmentName != null){
            val compartmentLine = CompartmentLine(width)
            compartmentLine.setTitle(compartmentName!!.getText())
            graphic.apply(oColor).apply(Position.y(ypos)).draw(compartmentLine)
        }
        val x = 4.0
        var y = stringBounder.calculateDimension(this.attributes[0].getFont(), this.attributes[0].toString()).height +
                stringBounder.getDescent(this.attributes[0].getFont(),this.attributes[0].toString())
        if (compartmentName != null){
            y += compartmentName!!.calculateDimension(stringBounder).height
        }
        y /= 2
        var bodyWidth = 0.0
        for(i in this.attributes) {
            bodyWidth = bodyWidth.coerceAtLeast(i.calculateDimension(stringBounder).width)
        }
        for(i in this.attributes) {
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

    fun addAttributes(string : String) {
        attributes.add(Text(string))
    }
}