package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.util.ArrayList

class CommentBody(body: ArrayList<String>) : withDimension {
    var body: ArrayList<Text>

    init{
        this.body = arrayListOf()
        for (str in body) {
            this.body.add(Text(str, FontConfiguration.default(14)))
        }
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        var width = 0.0
        var height = 10.0
        for(i in this.body) {
            width = Math.max(width,i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return Dimension(width, height)
    }

    override fun draw(graphic : Graphic){
        val stringBounder: StringBounder = graphic.getStringBounder()
        var x = 4.0
        var y = stringBounder.calculateDimension(this.body[0].getFont(), this.body[0].toString()).height -
                stringBounder.getDescent(this.body[0].getFont(), this.body[0].toString())
        y /= 2
        graphic.apply(Position(x,y))
        for(i in this.body) {
            i.draw(graphic.apply(Position.y(y)))
            y = stringBounder.calculateDimension(i.getFont(), i.toString()).height
        }
    }
}