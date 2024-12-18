package org.wse.modelcopilot.util.model2diagramgenerator.notation.useCase

import net.sourceforge.plantuml.klimt.Fashion
import net.sourceforge.plantuml.skin.ActorStickMan
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OStroke
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.awt.Color

class Actor : WithDimension {
    private val headDiam = 16.0
    private val armsLength = 26.0
    private val armsY = 20.0
    private val bodyLength = 27.0
    private val legsX = 13.0
    private val legsY = 15.0

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return Dimension(0.0,0.0)
    }

    override fun draw(graphic: Graphic) {
        val lineColor = OColor(Color.BLACK)
        val backColor = OColor(Color.WHITE)
        val stroke = OStroke(0.0,0.0,1.5)
        val head = Ellipse(headDiam,headDiam,false)
        graphic.apply(stroke).apply(backColor.back()).apply(lineColor).apply(Position.x(5.0)).draw(head)
        val arms = Line(armsLength,0.0)
        graphic.apply(stroke).apply(lineColor).apply(Position.y(armsY)).draw(arms)
        val body = Line(0.0,bodyLength)
        graphic.apply(stroke).apply(lineColor).apply(Position(13.0,16.0)).draw(body)
        val legsL = Line(-legsX,legsY)
        val legsR = Line(legsX,legsY)
        graphic.apply(stroke).apply(lineColor).apply(Position(13.0,headDiam + bodyLength)).draw(legsL)
        graphic.apply(stroke).apply(lineColor).apply(Position(13.0,headDiam + bodyLength)).draw(legsR)
    }
}