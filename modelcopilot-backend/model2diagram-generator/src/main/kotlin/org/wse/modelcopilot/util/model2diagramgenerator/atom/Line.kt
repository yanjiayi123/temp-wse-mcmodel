package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.ULine

class Line(x : Double, y : Double) : Shape {
    private var x : Double
    private var y : Double

    init {
        this.x = x
        this.y = y
    }

    fun getX() : Double {
        return this.x
    }
    fun getY() : Double {
        return this.y
    }
}