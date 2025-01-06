package org.wse.modelcopilot.util.model2diagramgenerator.notation.action

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color

class JoinNode (width : Double) : WithDimension {
    var width : Double
    val height = 6.0
    init {
        this.width = width
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val lineColor = OColor(Color.BLACK)
        val backgroundColor = OColor(Color.BLACK)
        val rect = Rectangle(width, height,0.0)
        graphic.apply(lineColor).apply(backgroundColor.back()).draw(rect)
    }
}