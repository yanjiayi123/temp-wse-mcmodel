package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

/**
 * Represents a circle shape, which is a special case of an ellipse with equal x and y radii.
 *
 * @param half the radius of the circle.
 * @param start the starting angle of the arc in degrees (default is 0.0).
 * @param extend the extent of the arc in degrees (default is 0.0).
 */
class Circle(
    half: Double,
    override var start: Double = 0.0,
    override var extend: Double = 0.0
) : Ellipse(half, half)