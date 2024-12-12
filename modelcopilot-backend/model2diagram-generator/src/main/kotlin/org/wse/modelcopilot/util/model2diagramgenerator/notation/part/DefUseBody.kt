package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.util.ArrayList

class DefUseBody(body: ArrayList<String>) : withDimension{
    var stereo : Text
    var body: ArrayList<Text>

    private var width : Double = 0.0

    init{
        this.body = arrayListOf()
        for (str in body) {
            this.body.add(Text(str, FontConfiguration.default(14)))
        }
        stereo = Text("attributes", FontConfiguration.default(12))
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension{
        var width = stereo.calculateDimension(stringBounder).width
        var height = 10.0 + stereo.calculateDimension(stringBounder).height
        for(i in this.body) {
            width = Math.max(width,i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        var x = 4.0
        var y = stringBounder.calculateDimension(this.body[0].getFont(), this.body[0].toString()).height -
                stringBounder.getDescent(this.body[0].getFont(),this.body[0].toString())
        y /= 2
        graphic.apply(Position.x(x ))
        var bodyWidth = 0.0
        for(i in this.body) {
            bodyWidth = Math.max(bodyWidth,i.calculateDimension(stringBounder).width)
        }
        val widthStereoAndBody = Math.max(stereo.calculateDimension(stringBounder).width,bodyWidth)

        val suppWith = Math.max(0.0, width - widthStereoAndBody)

        val h1 = suppWith / 2
        val xStereo = (widthStereoAndBody - stereo.calculateDimension(stringBounder).width) / 2 + h1
        stereo.draw(graphic.apply(Position(xStereo, y)))
        graphic.apply(Position.x(-xStereo))
        for(i in this.body) {
            i.draw(graphic.apply(Position.y(y)))
            y = stringBounder.calculateDimension(i.getFont(), i.toString()).height
        }
    }

    private fun setWidth(width: Double) {
        this.width = width
    }

    fun draw(graphic : Graphic, width: Double){
        setWidth(width)
        draw(graphic)
    }
}