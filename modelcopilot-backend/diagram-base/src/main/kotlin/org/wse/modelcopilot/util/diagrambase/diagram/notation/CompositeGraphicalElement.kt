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

    /**
     * Builds the composite element. This method can be overridden to define custom build logic.
     */
    open fun build() {
        // Default implementation does nothing.
    }
}