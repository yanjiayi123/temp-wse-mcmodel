package org.wse.modelcopilot.util.model2diagramgenerator.notation.action

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OStroke
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color
import kotlin.math.sqrt

class DecisionNode : WithDimension {
    var polygon : Polygon = Polygon()

    init{
        polygon.addPoint(0.0,0.0)
        polygon.addPoint(0.0,20.0)
        polygon.addPoint(20.0,20.0)
        polygon.addPoint(20.0,0.0)
        polygon.addPoint(0.0,0.0)
        polygon.rotate(Math.PI / 4)
    }
    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(sqrt(2.0) * 20.0, sqrt(2.0) * 20.0)
    }

    override fun draw(graphic: Graphic) {
        val lineColor = OColor(Color.BLACK)
        val stroke = OStroke(0.0,0.0,0.5)
        graphic.apply(lineColor).apply(stroke).draw(polygon)
    }
}