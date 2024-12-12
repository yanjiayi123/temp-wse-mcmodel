package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension
import java.awt.Color

class Comment(header : CommentHeader,body : CommentBody) : withDimension {
    var header : CommentHeader
    var body : CommentBody

    init{
        this.header = header
        this.body = body
    }


    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder).add(6.0,0.0)
        val dimHeader = header.calculateDimension(stringBounder)
        val color = OColor(Color(0,0,0))

        val border = Polygon()
        border.addPoint(0.0,0.0)
        border.addPoint(0.0,dimTotal.height)
        border.addPoint(dimTotal.width,dimTotal.height)
        border.addPoint(dimTotal.width,10.0)
        border.addPoint(dimTotal.width-10,0.0)
        border.addPoint(0.0,0.0)
        graphic.apply(color).draw(border)

        var border2 = Polygon()

        border2.addPoint(dimTotal.width-10,0.0)
        border2.addPoint(dimTotal.width-10,10.0)
        border2.addPoint(dimTotal.width,10.0)
        border2.addPoint(dimTotal.width-10,0.0)
        graphic.apply(color).draw(border2)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        body.draw(graphic)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val width = Math.max(header.calculateDimension(stringBounder).width,body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return Dimension(width, height)
    }
}