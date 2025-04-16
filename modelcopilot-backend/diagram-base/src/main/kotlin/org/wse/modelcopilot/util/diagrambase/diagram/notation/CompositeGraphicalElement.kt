package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement

/**
 * Represents a composite graphical element that can contain multiple child elements.
 *
 * This class is used to group multiple [GraphicalElement] instances into a single composite element.
 */
abstract class CompositeGraphicalElement : GraphicalElement() {
    /** A list of child graphical elements. */
    var elements = mutableListOf<GraphicalElement>()
}