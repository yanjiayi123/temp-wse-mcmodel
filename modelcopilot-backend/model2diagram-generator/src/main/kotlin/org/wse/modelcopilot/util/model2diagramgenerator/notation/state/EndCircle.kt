package org.wse.modelcopilot.util.model2diagramgenerator.notation.state

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color

class EndCircle() : WithDimension {
    private val diameterLarge = 22.0
    private val diameterSmall = 12.0

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(diameterLarge,diameterLarge)
    }

    override fun draw(graphic: Graphic) {
        val circleLarge = Ellipse(diameterLarge,diameterLarge,false)
        val backColor = OColor(Color.BLACK)
        val lineColor = OColor(Color.BLACK)
        graphic.apply(OColor(Color.WHITE).back()).apply(lineColor).draw(circleLarge)

        val circleSmall = Ellipse(diameterSmall,diameterSmall)
        graphic.apply(backColor.back()).apply(lineColor).apply(Position(5.0,5.0)).draw(circleSmall)
    }
}