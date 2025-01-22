package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.GraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape.Circle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape.IsoscelesTriangle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape.Rectangle

class SmilingFace : GraphicalNotation() {
    val circle = Circle(20.0)
    val rectangle1 = Rectangle(5.0, 5.0)
    val rectangle2 = Rectangle(5.0, 5.0)
    val isoscelesTriangle = IsoscelesTriangle(5.0, 5.0)

    init {
        val elements = mutableListOf<GraphicalElement>()
        elements.add(circle)
        elements.add(rectangle1)
        elements.add(rectangle2)
        elements.add(isoscelesTriangle)
    }

}