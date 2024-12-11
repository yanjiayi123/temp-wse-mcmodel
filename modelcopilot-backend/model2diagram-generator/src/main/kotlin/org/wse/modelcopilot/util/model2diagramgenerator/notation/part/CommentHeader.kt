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

class CommentHeader(stereo : String, identification : String) {
    var stereo : AtomText
    var identification : AtomText

    init {
        this.stereo = AtomText(stereo, FontConfiguration.create(
            UFont.build("SansSerif",2,12),
            HColorSimple.create(Color(0,0,0)), HColorSimple.create(Color(0,0,255)),
            UStroke(0.0,0.0,1.0),8))
        this.identification = AtomText(identification, FontConfiguration.blackBlueTrue(UFont.build("SansSerif", 0, 14)))
    }

    fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        val idDim = identification.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        val width = Math.max(stereoDim.width, idDim.width)
        val height = stereoDim.height + idDim.height + 10
        return XDimension2D(width, height)
    }

    fun draw(graphic: Graphic, width : Double, height : Double) {
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        val idDim = identification.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        val widthStereoAndName = Math.max(stereoDim.width, idDim.width)
        val suppWith = Math.max(0.0, width - widthStereoAndName)

        val h1 = suppWith / 2

        val diffHeight = height - stereoDim.height - idDim.height
        val xStereo = (widthStereoAndName - stereoDim.width) / 2 + h1
        val yStereo = diffHeight / 2
        stereo.draw(graphic.apply(Position(xStereo, yStereo)))
        graphic.apply(Position.x(-xStereo))

        val xName = (widthStereoAndName - idDim.width) / 2 + h1
        val yName = diffHeight / 2 + stereoDim.height / 2
        identification.draw(graphic.apply(Position(xName, yName)))

        graphic.apply(Position.x(-xName))
    }
}