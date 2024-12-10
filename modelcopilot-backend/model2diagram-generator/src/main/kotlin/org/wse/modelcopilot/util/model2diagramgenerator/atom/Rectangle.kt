package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.URectangle

class Rectangle(width : Double, height : Double,rounded : Double) : Shape {
    //var uRectangle : URectangle
    var width : Double
    var height : Double
    var rounded : Double

    init {
        this.width = width
        this.height = height
        this.rounded = rounded
    }

    fun getMyWidth() : Double {
        return width
    }

    fun getMyHeight() : Double {
        return height
    }

    fun getMyRounded() : Double {
        return rounded
    }
}