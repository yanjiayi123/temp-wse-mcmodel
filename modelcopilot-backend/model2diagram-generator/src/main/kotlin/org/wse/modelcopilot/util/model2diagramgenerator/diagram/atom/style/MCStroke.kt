package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style

/**
 * Represents the stroke style of a shape, including dash pattern and thickness.
 *
 * @param dashVisible The length of the visible dash segment.
 * @param dashSpace The length of the space between dashes.
 * @param thickness The thickness of the stroke.
 */

class MCStroke(var dashVisible : Double, var dashSpace : Double, var thickness : Double) {
    companion object {
        fun default() : MCStroke {
            return MCStroke(0.0,0.0,1.0)
        }

        fun defaultDotted() : MCStroke {
            return MCStroke(4.0, 3.0, 1.0)
        }
    }
}