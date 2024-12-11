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

class DefUseBody(body: ArrayList<String>) {
    var stereo : AtomText
    var body: ArrayList<AtomText>

    init{
        this.body = arrayListOf()
        for (str in body) {
            this.body.add(AtomText(str, FontConfiguration.blackBlueTrue(UFont.build("SansSerif", 0, 14))))
        }
        stereo = AtomText("attributes", FontConfiguration.create(UFont.build("SansSerif",2,12),
            HColorSimple.create(Color(0,0,0)), HColorSimple.create(Color(0,0,255)),
            UStroke(0.0,0.0,1.0),8))
    }

    fun calculateDimension(stringBounder: StringBounder): XDimension2D{
        var width = stereo.calculateDimension(stringBounder).width
        var height = 10.0 + stereo.calculateDimension(stringBounder).height
        for(i in this.body) {
            width = Math.max(width,i.calculateDimension(stringBounder).width)
            height += i.calculateDimension(stringBounder).height
        }
        return XDimension2D(width, height)
    }

    fun draw(graphic : Graphic,width : Double){
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        var x = 4.0
        var y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), this.body[0].toString()).height - stringBounder.getDescent(UFont.build("SansSerif", 0, 14),this.body[0].toString())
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
            y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), i.toString()).height
        }
    }
}