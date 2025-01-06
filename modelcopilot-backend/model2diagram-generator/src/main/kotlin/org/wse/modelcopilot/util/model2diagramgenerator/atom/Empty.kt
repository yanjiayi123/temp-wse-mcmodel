package org.wse.modelcopilot.util.model2diagramgenerator.atom

class Empty(width : Double, height : Double) : Shape {
    var width : Double
    var height : Double

    init {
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