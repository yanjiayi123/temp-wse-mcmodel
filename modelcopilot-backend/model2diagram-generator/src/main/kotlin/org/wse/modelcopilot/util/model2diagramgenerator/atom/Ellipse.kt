package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.shape.UEllipse

class Ellipse(width: Double, height: Double, start: Double, extend: Double) : Shape {
    var width : Double
    var height : Double
    var start : Double
    var extend : Double
    init {
        this.width = width
        this.height = height
        this.start = start
        this.extend = extend
    }

    fun getMyWidth() : Double {
        return width
    }
    fun getMyHeight() : Double {
        return height
    }
    fun getMyStart() : Double {
        return start
    }
    fun getMyExtend() : Double {
        return extend
    }
}