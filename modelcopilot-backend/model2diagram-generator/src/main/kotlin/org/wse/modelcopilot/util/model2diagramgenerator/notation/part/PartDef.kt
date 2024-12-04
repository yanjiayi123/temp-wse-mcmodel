package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.MagneticBorder
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension

class PartDef(header: PartDefHeader) : withDimension {
    val header : PartDefHeader

    init {
        this.header = header
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()!!
        val dimTotal = calculateDimension(stringBounder)
        val dimHeader = header.calculateDimension(stringBounder)
        header.draw(graphic.apply(UTranslate(5.0,5.0)), dimTotal.width, dimHeader.height)
    }

    override fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        return header.calculateDimension(stringBounder)
    }
}
