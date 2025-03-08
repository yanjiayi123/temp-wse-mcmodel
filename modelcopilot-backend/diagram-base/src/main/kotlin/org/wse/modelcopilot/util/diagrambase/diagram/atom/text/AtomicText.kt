package org.wse.modelcopilot.util.diagrambase.diagram.atom.text

import java.awt.Font
import java.awt.Graphics2D
import org.wse.modelcopilot.util.diagrambase.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Shape
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import java.awt.FontMetrics
import java.awt.image.BufferedImage

/**
 * Represents text in a diagram with configurable font settings.
 *
 * @param text The text content.
 * @param fontConfig The font configuration (default is [FontConfiguration.default]).
 */
class AtomicText(var text: String, var fontConfig: FontConfiguration = FontConfiguration.default()) : Shape() {

    /**
     * Calculates the dimensions (width and height) of the text based on its font configuration.
     *
     * @return A [Dimension] object representing the text's width and height.
     */
    fun calculateDimension(): Dimension {
        val font: Font = fontConfig.font
        val image = BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
        val graphics: Graphics2D = image.createGraphics()
        graphics.font = font

        val fontMetrics: FontMetrics = graphics.fontMetrics
        val width = fontMetrics.stringWidth(text).toDouble()
        val height = fontMetrics.height.toDouble()

        graphics.dispose()

        return Dimension(width, height)
    }

    override fun build() {}
}