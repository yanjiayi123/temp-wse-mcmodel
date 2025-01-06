package org.wse.modelcopilot.util.model2diagramgenerator.atom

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

    fun rotate(theta: Double) {
        if(theta == 0.0) return

    }
}