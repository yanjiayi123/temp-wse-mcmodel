package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UStroke
import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import java.awt.Color
import java.util.ArrayList

class CommentBody(body: ArrayList<String>) {
    var body: ArrayList<AtomText>

    init{
        this.body = arrayListOf()
        for (str in body) {
            this.body.add(AtomText(str, FontConfiguration.blackBlueTrue(UFont.build("SansSerif", 0, 14))))
        }
    }

    fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        var width = 0.0
        var height = 10.0
        for(i in this.body) {
            width = Math.max(width,i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return XDimension2D(width, height)
    }

    fun draw(graphic : Graphic){
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        var x = 4.0
        var y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), this.body[0].toString()).height - stringBounder.getDescent(
            UFont.build("SansSerif", 0, 14),this.body[0].toString())
        y /= 2
        graphic.apply(Position(x,y))
        for(i in this.body) {
            i.draw(graphic.apply(Position.y(y)))
            y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), i.toString()).height
        }
    }
}