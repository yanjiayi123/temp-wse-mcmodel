package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape

/**
 * An ellipse shape defined by its width, height, and optional arc parameters.
 *
 * @param width the width of the ellipse.
 * @param height the height of the ellipse.
 * @param start the starting angle of the arc in degrees (default is 0.0).
 * @param extend the angular extent of the arc in degrees (default is 0.0).
 */
open class Ellipse(
    var width: Double,
    var height: Double,
    var start: Double = 0.0,
    var extend: Double = 0.0
) : Shape()