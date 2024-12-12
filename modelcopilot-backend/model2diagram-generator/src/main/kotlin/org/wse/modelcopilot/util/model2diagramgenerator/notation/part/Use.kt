package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.awt.Color

class Use (header: DefUseHeader, body: DefUseBody) : withDimension {
    val header : DefUseHeader
    val body : DefUseBody

    init {
        this.header = header
        this.body = body
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder).add(6.0,0.0)
        val dimHeader = header.calculateDimension(stringBounder)
        var oColor = OColor(Color(0,0,0))
        val border = Rectangle(dimTotal.width,dimTotal.height,25.0)
        graphic.apply(oColor).draw(border)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        val y = stringBounder.calculateDimension(FontConfiguration.default(14).font, "a").height -
                stringBounder.getDescent(FontConfiguration.default(14).font,"a")

        val line = Line(dimTotal.width,0.0)
        graphic.apply(Position.y(y/2)).draw(line)
        body.draw(graphic, dimHeader.width)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val width = Math.max(header.calculateDimension(stringBounder).width,body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return Dimension(width, height)
    }
}