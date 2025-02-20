package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style

import java.awt.Color

/**
 * Represents the style properties of a graphical element, including color, background color, and stroke.
 *
 * @param color the color of the element (default is Color.BLACK).
 * @param backgroundColor the background color of the element (default is Color.WHITE).
 * @param stroke the stroke style of the element (default is MCStroke.default()).
 */
class Style(
    var color: Color = Color.BLACK,
    var backgroundColor: Color = Color.WHITE,
    var stroke: MCStroke = MCStroke.default()
) {
    companion object {
        /**
         * Returns a default style with black color, white background, and default stroke.
         */
        fun default(): Style {
            return Style()
        }
    }
}