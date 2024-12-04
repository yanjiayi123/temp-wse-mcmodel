package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.URectangle

class Rectangle(width : Double, height : Double) : Shape {
    //var uRectangle : URectangle
    var width : Double
    var height : Double

    init {
        //uRectangle = URectangle.build(width, height)
        this.width = width
        this.height = height
    }

    fun getMyWidth() : Double {
        return width
    }

    fun getMyHeight() : Double {
        return height
    }
}