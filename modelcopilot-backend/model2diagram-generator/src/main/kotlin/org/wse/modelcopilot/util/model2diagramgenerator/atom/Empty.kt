package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UEmpty

class Empty(width : Double, height : Double) : Shape {
    var uEmpty : UEmpty
    var width : Double
    var height : Double

    init {
        this.width = width
        this.height = height
        uEmpty = UEmpty(width, height)
    }
    fun getMyWidth() : Double {
        return width
    }
    fun getMyHeight() : Double {
        return height
    }
}