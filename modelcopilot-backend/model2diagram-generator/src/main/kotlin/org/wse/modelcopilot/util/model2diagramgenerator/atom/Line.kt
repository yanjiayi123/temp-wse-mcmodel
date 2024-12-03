package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.ULine

class Line(x : Double, y : Double) : Shape {
    var uLine : ULine

    init {
        uLine = ULine(x, y)
    }

    override fun getShape(): UShape {
        return uLine
    }
}