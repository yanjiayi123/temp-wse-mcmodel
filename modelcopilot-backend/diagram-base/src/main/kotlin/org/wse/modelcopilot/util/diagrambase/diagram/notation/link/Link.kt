package org.wse.modelcopilot.util.diagrambase.diagram.notation.link

import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Line
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.extremity.Extremity

class Link(extremity: Extremity): CompositeGraphicalElement() {
    init {
        elements.add(extremity)
    }
}