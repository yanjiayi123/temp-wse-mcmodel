package org.wse.modelcopilot.util.model2diagramgenerator.smile;

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint;
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Circle;
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.IsoscelesTriangle;
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Rectangle;
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.MCStroke;
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style;
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement;
import java.awt.Color;

/**
 * Represents a smiling face composed of basic geometric shapes.
 * The face consists of a circle (head), two rectangles (eyes), and a triangle (mouth).
 */
class SmilingFace : CompositeGraphicalElement() {
    // Head (circle)
    val circle = Circle(50.0)
    // Left eye (rectangle)
    val rectangle1 = Rectangle(10.0, 10.0)
    // Right eye (rectangle)
    val rectangle2 = Rectangle(10.0, 10.0)
    // Mouth (isosceles triangle)
    val isoscelesTriangle = IsoscelesTriangle(10.0, 10.0)

    /**
     * Initializes the smiling face by setting styles, positions, and adding elements to the composite.
     */
    init {
        // Configure the head
        circle.style = Style(Color.PINK, Color.PINK, MCStroke.default())
        circle.startingPoint = MCPoint(10.0, 10.0)
        elements.add(circle)

        // Configure the left eye
        rectangle1.style = Style(Color.GREEN, Color.GREEN, MCStroke.default())
        rectangle1.startingPoint = MCPoint(15.0, 15.0)
        elements.add(rectangle1)

        // Configure the right eye
        rectangle2.style = Style(Color.BLUE, Color.BLUE, MCStroke.default())
        rectangle2.startingPoint = MCPoint(25.0, 15.0)
        elements.add(rectangle2)

        // Configure the mouth
        isoscelesTriangle.style = Style(Color.ORANGE, Color.ORANGE, MCStroke.default())
        isoscelesTriangle.startingPoint = MCPoint(22.5, 26.0)
        elements.add(isoscelesTriangle)
    }
}