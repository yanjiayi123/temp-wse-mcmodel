package org.wse.modelcopilot.util.model2diagramgenerator.atom


class Rectangle(width : Double, height : Double,rounded : Double) : Shape {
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