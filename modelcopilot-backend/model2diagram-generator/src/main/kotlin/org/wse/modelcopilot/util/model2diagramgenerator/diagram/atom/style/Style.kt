package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style

import java.awt.Color

/**
 * The properties of the graph can be configured
 */
class Style(var color : Color = Color.BLACK,
            var backgroundColor : Color = Color.WHITE,
            var stroke : MCStroke = MCStroke.default()
) {

    companion object {
        fun default() : Style {
            return Style()
        }
    }
}