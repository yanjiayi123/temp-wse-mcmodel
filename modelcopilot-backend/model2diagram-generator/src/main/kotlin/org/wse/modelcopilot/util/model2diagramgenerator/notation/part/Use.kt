package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import java.awt.Color

class Use (stereo : String, name : String?=null,bodies : ArrayList<Body>?=null) : EntityImage {
    private val stereo : String
    private val name : String
    private val header : Header
    private var bodies : ArrayList<Body>?=null
    private var type : String?
    private var isSimple : Boolean

    init {
        this.stereo = Char(171) + stereo + Char(187)
        if (name != null) {
            this.name = name
        }else{
            this.name = ""
        }
        this.header = Header(this.stereo,this.name)
        if (bodies != null) {
            this.bodies = bodies
        }
        else{
            this.bodies = null
        }
        this.type = null
        this.isSimple = false
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val dimTotal = calculateDimension(stringBounder)
        val dimHeader = header.calculateDimension(stringBounder)
        val oColor = OColor(Color(0,0,0))
        val backColor = OColor(Color(209,223,242))
        val border = Rectangle(dimTotal.width,dimTotal.height,25.0)
        graphic.apply(backColor.back()).apply(oColor).draw(border)

        header.draw(graphic, dimTotal.width, dimHeader.height)

        if (!isSimple) {
            var ypos = -stringBounder.calculateDimension(FontConfiguration.default(14).font, "a").height -
                    stringBounder.getDescent(FontConfiguration.default(14).font,"a")
            ypos /= 2


            for (body in bodies!!) {
                body.draw(graphic, dimTotal.width,dimHeader.height + ypos)
                ypos += body.calculateDimension(stringBounder).height
            }
        }
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        var width = header.calculateDimension(stringBounder).width
        var height = header.calculateDimension(stringBounder).height
        if (!isSimple){
            if (bodies == null) {
                bodies = arrayListOf(Body("", arrayListOf("")))
            }
            for(body in bodies!!){
                width = width.coerceAtLeast(body.calculateDimension(stringBounder).width)
                height += body.calculateDimension(stringBounder).height
            }
        }
        return Dimension(width+6.0, height)
    }
    override fun getShapeType(): ShapeType {
        return ShapeType.RECTANGLE
    }

    fun setType(type : String?){
        this.type = type
    }

    fun getType() : String? {
        return type
    }

    fun setView(isSimple : Boolean){
        this.isSimple = isSimple
    }
}