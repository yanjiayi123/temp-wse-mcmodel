package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import java.awt.Color

class Comment(name : String,text : ArrayList<String>) : EntityImage {
    private val stereo : String
    private val name : String
    private val text : ArrayList<String>
    private val header : Header
    private val body : Body

    init {
        this.stereo = Char(171) + "comment" + Char(187)
        this.name = name
        this.text = text
        this.header = Header(this.stereo,this.name)
        this.body = Body("",this.text)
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

        val border2 = Polygon()

        border2.addPoint(dimTotal.width-10,0.0)
        border2.addPoint(dimTotal.width-10,10.0)
        border2.addPoint(dimTotal.width,10.0)
        border2.addPoint(dimTotal.width-10,0.0)
        graphic.apply(color).draw(border2)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        body.draw(graphic, dimTotal.width, dimHeader.height - 10)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val width =
            header.calculateDimension(stringBounder).width.coerceAtLeast(body.calculateDimension(stringBounder).width)
        val height = header.calculateDimension(stringBounder).height + body.calculateDimension(stringBounder).height
        return Dimension(width, height)
    }

    override fun getShapeType(): ShapeType {
        return ShapeType.RECTANGLE
    }
}