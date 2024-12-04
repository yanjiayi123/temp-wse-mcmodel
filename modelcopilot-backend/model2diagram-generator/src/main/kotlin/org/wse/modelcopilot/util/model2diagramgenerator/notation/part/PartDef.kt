package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.awt.Color

class PartDef(header: PartDefHeader,body: PartDefBody) : withDimension {
    val header : PartDefHeader
    val body : PartDefBody

    init {
        this.header = header
        this.body = body
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        val dimTotal = calculateDimension(stringBounder).delta(6.0,0.0)
        val dimHeader = header.calculateDimension(stringBounder)
        var hColor = HColorSimple.create(Color(0,0,0))
        val border = Rectangle(dimTotal.width,dimTotal.height)
        graphic.apply(hColor).drawShape(border)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        val y = stringBounder.calculateDimension(UFont.build("SansSerif", 0, 14), "a").height - stringBounder.getDescent(
            UFont.build("SansSerif", 0, 14),"a")

        val line = Line(dimTotal.width,0.0)
        graphic.apply(UTranslate.dy(y/2)).drawShape(line)
        body.draw(graphic,dimHeader.width)
    }

    override fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        val width = Math.max(header.calculateDimension(stringBounder).width,body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return XDimension2D(width, height)
    }
}
