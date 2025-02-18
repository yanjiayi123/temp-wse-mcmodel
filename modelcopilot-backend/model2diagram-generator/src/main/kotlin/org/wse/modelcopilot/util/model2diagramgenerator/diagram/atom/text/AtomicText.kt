package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text

import java.awt.Font
import java.awt.Graphics2D
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Shape
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension
import java.awt.FontMetrics
import java.awt.image.BufferedImage

/**
 * all text in diagram
 */
class AtomicText(var text: String,
                 var fontConfig: FontConfiguration = FontConfiguration.default()
) : Shape(){
    fun calculateDimension() : Dimension{
        // 获取 Font 对象
        val font: Font = fontConfig.font

        // 创建一个虚拟的 Graphics 对象，通常可以通过继承 JPanel 或 Canvas 获得
        val image = BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
        val graphics: Graphics2D = image.createGraphics() // 获取 Graphics2D 对象
        graphics.font = font

        // 获取 FontMetrics
        val fontMetrics: FontMetrics = graphics.fontMetrics

        // 获取文本的宽度和高度
        val width = fontMetrics.stringWidth(text).toDouble()
        val height = fontMetrics.height.toDouble()

        // 释放资源
        graphics.dispose()

        return Dimension(width,height)
    }
}