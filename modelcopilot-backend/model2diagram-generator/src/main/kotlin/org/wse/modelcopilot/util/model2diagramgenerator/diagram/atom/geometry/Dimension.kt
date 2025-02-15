package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry

/**
 * Attributes belonging to the graphical notation that contain length, width, and rotation Angle information
 */

class Dimension(var width: Double = 0.0, var height : Double = 0.0) {
    fun add(width: Double, height: Double) : Dimension {
        return Dimension(this.width + width, this.height + height)
    }
}