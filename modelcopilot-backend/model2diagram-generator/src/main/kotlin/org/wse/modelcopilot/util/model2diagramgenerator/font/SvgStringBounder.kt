package org.wse.modelcopilot.util.model2diagramgenerator.font

import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.font.UFontContext
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import java.awt.Font
import java.awt.image.BufferedImage

class SvgStringBounder : StringBounder {
    private val imDummy = BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB)
    private val gg = imDummy.createGraphics()
    private val frc = gg.fontRenderContext

    override fun calculateDimension(font: Font, text: String): Dimension {
        if (text.isEmpty()) return Dimension(0.0, 0.0)

        val fm = gg.getFontMetrics(font)
        val rect = fm.getStringBounds(text, gg)
        return Dimension(rect.width, rect.height)
    }

    override fun getDescent(font: Font, text: String): Double {
        val lineMetrics = font.getLineMetrics(text, frc)
        return lineMetrics.descent.toDouble()
    }
}