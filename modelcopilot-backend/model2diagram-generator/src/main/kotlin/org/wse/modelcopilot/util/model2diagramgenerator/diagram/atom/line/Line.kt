package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.AtomicGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * Represents a straight line defined by an ending point.
 *
 * @param endingPoint the ending point of the line (default is MCPoint.zero()).
 */
class Line(var endingPoint: MCPoint = MCPoint.zero()) : AtomicGraphicalElement() {

    /**
     * Calculates the length of the line.
     */
    fun getLength(): Double {
        return endingPoint.distanceTo(this.startingPoint)
    }
}