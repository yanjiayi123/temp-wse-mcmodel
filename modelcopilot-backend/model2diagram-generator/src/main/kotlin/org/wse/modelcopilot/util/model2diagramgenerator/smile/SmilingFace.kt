package org.wse.modelcopilot.util.model2diagramgenerator.smile

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.IsoscelesTriangle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.MCStroke
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.CompositeGraphicalElement
import java.awt.Color

class SmilingFace : CompositeGraphicalElement() {
    val circle = Circle(50.0)
    val rectangle1 = Rectangle(10.0, 10.0)
    val rectangle2 = Rectangle(10.0, 10.0)
    val isoscelesTriangle = IsoscelesTriangle(10.0, 10.0)

    init {
        circle.style = Style(Color.PINK, Color.PINK, MCStroke.default())
        circle.startingPoint = MCPoint(10.0, 10.0)
        elements.add(circle)
        rectangle1.style = Style(Color.GREEN, Color.GREEN, MCStroke.default())
        rectangle1.startingPoint = MCPoint(15.0, 15.0)
        elements.add(rectangle1)
        rectangle2.style = Style(Color.BLUE, Color.BLUE, MCStroke.default())
        rectangle2.startingPoint = MCPoint(25.0, 15.0)
        elements.add(rectangle2)
        isoscelesTriangle.style = Style(Color.ORANGE,  Color.ORANGE, MCStroke.default())
        isoscelesTriangle.startingPoint = MCPoint(22.5, 26.0)
        elements.add(isoscelesTriangle)
    }

}