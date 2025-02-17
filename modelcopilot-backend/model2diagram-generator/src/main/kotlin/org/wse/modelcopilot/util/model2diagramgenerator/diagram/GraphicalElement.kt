package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style

/**
 * an element can be graphed
 */
abstract class GraphicalElement(
    var startingPoint : MCPoint = MCPoint.zero(),
    var layer : Int = 0,
    var visible : Boolean = true,
    var style: Style = Style.default()) {

}

