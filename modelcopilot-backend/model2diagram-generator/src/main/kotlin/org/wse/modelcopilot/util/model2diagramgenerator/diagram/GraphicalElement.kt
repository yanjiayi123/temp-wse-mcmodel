package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.ColorCounter

/**
 * Represents an abstract graphical element that can be rendered.
 *
 * @param startingPoint the starting point of the element (default is MCPoint.zero()).
 * @param layer the layer of the element (default is 0).
 * @param visible the visibility of the element (default is true).
 * @param style the style of the element (default is Style.default()).
 */
abstract class GraphicalElement(
    var startingPoint: MCPoint = MCPoint.zero(),
    var layer: Int = 0,
    var visible: Boolean = true,
    var style: Style = Style.default(),
    var dimension: Dimension = Dimension(),
    var id: Int = ColorCounter.get(),
    var innerDiagram: MutableList<GraphicalElement> = mutableListOf<GraphicalElement>(),
)