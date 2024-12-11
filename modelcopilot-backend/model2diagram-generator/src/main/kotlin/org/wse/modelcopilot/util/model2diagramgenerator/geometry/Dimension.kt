package org.wse.modelcopilot.util.model2diagramgenerator.geometry

class Dimension(width : Double, height : Double) {
    var width : Double
    var height : Double

    init {
        require(width >= 0.0)
        require(height >= 0.0)
        if (!java.lang.Double.isNaN(width) && !java.lang.Double.isNaN(height)) {
            this.width = width
            this.height = height
        } else {
            throw IllegalArgumentException()
        }
    }

    fun add(width: Double, height: Double) : Dimension {
        return Dimension(this.width + width, this.height + height)
    }
}