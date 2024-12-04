package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.ULine

class Line(x : Double, y : Double) : Shape {
    var x : Double
    var y : Double

    init {
        this.x = x
        this.y = y
    }

    fun getMyX() : Double {
        return this.x
    }
    fun getMyY() : Double {
        return this.y
    }
}