package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.AtomicGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

/**
 * Straight line
 */

abstract class Line(var endingPoint : MCPoint = MCPoint.zero()) : AtomicGraphicalElement() {
}