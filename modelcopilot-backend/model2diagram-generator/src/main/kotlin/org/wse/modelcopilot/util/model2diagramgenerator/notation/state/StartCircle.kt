package org.wse.modelcopilot.util.model2diagramgenerator.notation.state

import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import java.awt.Color

class StartCircle() : EntityImage {
    private val diameter = 20.0

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(diameter,diameter)
    }

    override fun draw(graphic: Graphic) {
        val circle = Ellipse(diameter,diameter)
        val backColor = OColor(Color.BLACK)
        val lineColor = OColor(Color.BLACK)
        graphic.apply(backColor.back()).apply(lineColor).draw(circle)
    }

    override fun getShapeType(): ShapeType {
        return ShapeType.CIRCLE
    }
}