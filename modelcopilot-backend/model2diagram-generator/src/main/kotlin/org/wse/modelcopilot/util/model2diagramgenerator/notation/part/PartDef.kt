package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.drawing.svg.UGraphicSvg
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.geom.MinMax
import net.sourceforge.plantuml.klimt.geom.MinMaxMutable
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import java.awt.Color

class PartDef(header: PartDefHeader,body: PartDefBody,startX : Double, startY : Double) : Drawable {
    val header : PartDefHeader
    val body : PartDefBody
    val startX : Double
    val startY : Double

    init {
        this.header = header
        this.body = body
        this.startX = startX
        this.startY = startY
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        val dimTotal = calculateDimension(stringBounder).delta(6.0,0.0)
        val dimHeader = header.calculateDimension(stringBounder)
        var hColor = HColorSimple.create(Color(0,0,0))
        val border = Rectangle(dimTotal.width,dimTotal.height)
        graphic.getParam()
        graphic.apply(hColor).draw(border)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        val y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), "a").height - stringBounder.getDescent(
            UFont.build("SansSerif", 0, 14),"a")

        val line = Line(dimTotal.width,0.0)
        graphic.apply(UTranslate.dy(y/2)).draw(line)
        body.draw(graphic,dimHeader.width)
    }

    override fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        val width = Math.max(header.calculateDimension(stringBounder).width,body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return XDimension2D(width, height)
    }

//    override fun getPos(graphic: Graphic) : MinMax{
//        val stringBounder: StringBounder = graphic.getStringBounder()!!
//        val dimTotal = calculateDimension(stringBounder).delta(6.0,0.0)
//        var minmax = MinMax.getEmpty(false)
//        minmax.addPoint(graphic.getPosX(), graphic.getPosY())
//        minmax.addPoint(graphic.getPosX() + dimTotal.width,graphic.getPosY() + dimTotal.height)
//        return minmax
//    }
}
