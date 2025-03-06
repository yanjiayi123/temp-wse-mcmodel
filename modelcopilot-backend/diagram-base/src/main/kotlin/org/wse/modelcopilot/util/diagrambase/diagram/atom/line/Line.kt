package org.wse.modelcopilot.util.diagrambase.diagram.atom.line

import org.wse.modelcopilot.util.diagrambase.diagram.atom.AtomicGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint

/**
 * Represents a straight line defined by an ending point.
 *
 * @param endingPoint the ending point of the line (default is MCPoint.zero()).
 */
class Line(var endingPoint: MCPoint = MCPoint.zero()) : AtomicGraphicalElement() {
    override fun build() {}
}