package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style

/**
 * an element can be graphed
 */
abstract class GraphicalElement(
    open var startingPoint : MCPoint = MCPoint.zero(),
    open var layer : Int = 0,
    open var visible : Boolean = true,
    open var style: Style = Style.default()) {

}

