package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UEmpty

class Empty(width : Double, height : Double) : Shape {
    var uEmpty : UEmpty

    init {
        uEmpty = UEmpty(width, height)
    }

    override fun getShape(): UShape {
        return uEmpty
    }
}