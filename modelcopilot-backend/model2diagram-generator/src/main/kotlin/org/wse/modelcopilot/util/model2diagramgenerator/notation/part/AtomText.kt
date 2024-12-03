package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Text
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import java.util.*

class AtomText(text: String, fontConfiguration: FontConfiguration) : Drawable {
    val text : String // 字符串暂时不支持有制表符，这层封装将来可以扩展支持边界留白、支持制表符的绘画
    val fontConfiguration : FontConfiguration

    init {
        this.text = text
        this.fontConfiguration = fontConfiguration
    }

    override fun calculateDimension(stringBounder: StringBounder): XDimension2D {
        val rect = stringBounder.calculateDimension(fontConfiguration.font, text)
        return XDimension2D(rect.width, rect.height)
    }

    override fun draw(graphic: Graphic) {
        var textColor = fontConfiguration.color
        var useFontConfiguration: FontConfiguration
        var backcolor = graphic.getParam()?.backcolor
        textColor = textColor.getAppropriateColor(backcolor)
        useFontConfiguration = fontConfiguration.changeColor(textColor)
        val tokenizer = StringTokenizer(text, "\t", true)

        val rect = graphic.getStringBounder()!!.calculateDimension(fontConfiguration.font, text)
        val ypos = rect.height / 2
        var x = 0.0
        if (tokenizer.hasMoreTokens()) {
            while (tokenizer.hasMoreTokens()) {
                val s = tokenizer.nextToken()
                val dim = graphic.getStringBounder()!!.calculateDimension(fontConfiguration.font, s)
                val text = Text(s, useFontConfiguration)
                graphic.apply(UTranslate(x, ypos)).drawShape(text)
                x += dim.width
            }
        }
    }
}