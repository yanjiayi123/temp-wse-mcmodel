package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.URectangle

class Rectangle(width : Double, height : Double) : Shape {
    var uRectangle : URectangle

    init {
        uRectangle = URectangle.build(width, height)
    }

    override fun getShape(): UShape {
        return uRectangle
    }
}