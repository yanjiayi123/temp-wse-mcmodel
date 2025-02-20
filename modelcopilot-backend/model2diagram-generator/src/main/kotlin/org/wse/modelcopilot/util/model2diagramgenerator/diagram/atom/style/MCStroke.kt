package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style

/**
 * Represents the stroke style of a shape, including dash pattern and thickness.
 *
 * @param dashVisible the length of the visible dash segment.
 * @param dashSpace the length of the space between dashes.
 * @param thickness the thickness of the stroke.
 */
class MCStroke(var dashVisible: Double, var dashSpace: Double, var thickness: Double) {
    companion object {
        /**
         * Returns a default stroke with no dashes and a thickness of 1.0.
         */
        fun default(): MCStroke {
            return MCStroke(0.0, 0.0, 1.0)
        }

        /**
         * Returns a default dotted stroke with a visible dash of 4.0, a space of 3.0, and a thickness of 1.0.
         */
        fun defaultDotted(): MCStroke {
            return MCStroke(4.0, 3.0, 1.0)
        }
    }
}