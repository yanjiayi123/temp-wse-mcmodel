package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style
import org.wse.modelcopilot.util.diagrambase.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.HeaderNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import java.awt.Color

/**
 * Represents a general view notation used in diagram generation.
 * This class defines a structured shape with a header and optional body sections.
 *
 * @param stereos A list of stereotypes associated with the notation.
 * @param name The name of the notation (optional).
 * @param bodies A list of feature notations representing compartments (optional).
 */
class GeneralViewNotation(stereos : MutableList<String>, name : String?=null,bodies : MutableList<FeatureNotation>?=null) : CompositeGraphicalElement(){
    val stereos : MutableList<String> = mutableListOf()
    val name : String
    var header : HeaderNotation
    var bodies : MutableList<FeatureNotation>?=null
    var type : String?=null
    var isSimple : Boolean

    init {
        for(stereo in stereos){
            this.stereos.add(Char(171) + stereo + Char(187))
        }

        if (name != null) {
            this.name = name
        }else{
            this.name = ""
        }
        this.header = HeaderNotation(this.stereos,this.name)
        if (bodies != null) {
            this.bodies = bodies
        }
        else{
            this.bodies = null
        }
        this.isSimple = false

        setPosition()
    }

    private fun setPosition(){
        elements.clear()
        this.dimension.width = this.header.width
        this.dimension.height = this.header.height
        if (!isSimple){
            if (bodies != null){
                for(body in bodies!!){
                    this.dimension.width = this.dimension.width.coerceAtLeast(body.width)
                    this.dimension.height += body.height
                }
            }
//            if (bodies == null) {
//                this.bodies = arrayListOf(FeatureNotation("", arrayListOf("")))
//            }
//            for(body in bodies!!){
//                this.width = this.width.coerceAtLeast(body.width)
//                this.height += body.height
//            }
        }
        this.dimension.width += 8.0

        val border = Rectangle(this.dimension.width,this.dimension.height,25.0)
        border.style = Style(Color.BLACK,Color.WHITE)
        elements.add(border)

        header.setWidthAndHeight(this.dimension.width,header.height)
        elements.add(header)

        if (!isSimple) {
            var ypos = 0.0
            if(this.bodies != null){
                for (body in this.bodies!!) {
                    body.setWidthAndYPos(this.dimension.width,header.height + ypos)
                    elements.add(body)
                    ypos += body.height
                }
            }
        }
    }

    /**
     * Adds a new feature compartment to the body sections.
     * If a compartment of the given type already exists, it appends attributes to it.
     * Otherwise, it creates a new feature notation and adds it to the list.
     *
     * @param compartmentType The type of the compartment.
     * @param list A list of attributes to be added to the compartment.
     */
    fun addBody(compartmentType : String, list : MutableList<String>){
        if (this.bodies == null) {
            this.bodies = arrayListOf(FeatureNotation(compartmentType, list))
            setPosition()
        }
        else{
            val existingBody = this.bodies!!.find { it.compartmentString == compartmentType }
            if (existingBody != null) {
                // 如果找到对应的 Feature，向其添加属性
                list.forEach { attribute -> existingBody.addAttribute(attribute) }
                setPosition()
            } else {
                // 如果没有找到对应的 Feature，创建新的 Feature 并插入到 bodies 中
                bodies!!.add(FeatureNotation(compartmentType, list))
                setPosition()
            }
        }
    }
}

