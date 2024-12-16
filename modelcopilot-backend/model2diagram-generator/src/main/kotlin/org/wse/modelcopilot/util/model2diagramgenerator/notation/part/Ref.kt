package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OStroke
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage.CompartmentLine
import java.awt.Color

class Ref (name : String,attributes : ArrayList<String>) : withDimension{
    private val stereo : String
    private val name : String
    private val attributes : ArrayList<String>
    private val header : Header
    private val body : Body

    init {
        this.stereo = Char(171) + "ref" + Char(187)
        this.name = name
        this.attributes = attributes
        this.header = Header(this.stereo,this.name)
        this.body = Body(this.attributes)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder).add(6.0,0.0)
        val dimHeader = header.calculateDimension(stringBounder)
        val oColor = OColor(Color(0,0,0))
        val stroke = OStroke(2.0,3.0,1.0)
        val border = Rectangle(dimTotal.width,dimTotal.height,25.0)
        graphic.apply(stroke).apply(oColor).draw(border)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        val y = stringBounder.calculateDimension(FontConfiguration.default(14).font, "a").height - stringBounder.getDescent(
            FontConfiguration.default(14).font,"a")

        val compartmentLine = CompartmentLine(dimTotal.width)
        compartmentLine.setTitle("attributes")
        graphic.apply(oColor).apply(Position.y(header.calculateDimension(stringBounder).height - y/2)).draw(compartmentLine)

        body.draw(graphic,dimHeader.width,dimHeader.height + compartmentLine.calculateDimension(stringBounder).height - y/2 - 10)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val width =
            header.calculateDimension(stringBounder).width.coerceAtLeast(body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return Dimension(width, height)
    }
}