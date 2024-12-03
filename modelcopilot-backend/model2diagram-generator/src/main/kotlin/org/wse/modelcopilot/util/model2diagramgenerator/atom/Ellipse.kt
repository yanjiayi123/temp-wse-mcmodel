package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UEllipse

class Ellipse(width: Double, height: Double, start: Double, extend: Double) : Shape {
    var uEllipse : UEllipse

    init {
        uEllipse = UEllipse(width,height,start,extend)
    }

    override fun getShape(): UShape {
        return uEllipse
    }
}