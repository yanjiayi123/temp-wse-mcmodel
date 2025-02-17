package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

/**
 * @param width The width of the ellipse.
 * @param height The height of the ellipse.
 * @param start The starting angle of the ellipse (default value is 0.0).
 * @param extend The angular extension of the ellipse, representing the end position of the arc (default value is 0.0).
 */

open class Ellipse(var width: Double, var height: Double,
                   open var start: Double = 0.0, open var extend: Double = 0.0) : Shape()