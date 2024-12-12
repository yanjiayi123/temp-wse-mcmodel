package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UStroke
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.font.UFont
import org.wse.modelcopilot.util.model2diagramgenerator.atom.AtomText
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.awt.Color

class Text(text: String, fontConfiguration: FontConfiguration) : withDimension {
    val text : String // 字符串暂时不支持有制表符，这层封装将来可以扩展支持边界留白、支持制表符的绘画
    val fontConfiguration : FontConfiguration

    init {
        this.text = text
        this.fontConfiguration = fontConfiguration
    }

    constructor(text : String) : this(text, FontConfiguration.default())

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val rect = stringBounder.calculateDimension(fontConfiguration.font, text)
        return Dimension(rect.width, rect.height)
    }

    override fun draw(graphic: Graphic) {
        val rect = graphic.getStringBounder()!!.calculateDimension(fontConfiguration.font, text)
        val ypos = rect.height / 2
        var x = 0.0
        val atomText = AtomText(text, fontConfiguration)
        graphic.apply(Position(x, ypos)).draw(atomText)
    }

}