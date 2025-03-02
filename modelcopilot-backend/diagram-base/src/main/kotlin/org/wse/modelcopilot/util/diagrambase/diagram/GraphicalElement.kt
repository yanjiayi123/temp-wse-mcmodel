package org.wse.modelcopilot.util.diagrambase.diagram

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style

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
) {
    fun moveDelta(point : MCPoint) {
        startingPoint.x += point.x
        startingPoint.y += point.y
    }

    fun moveDelta(x : Double, y : Double) {
        startingPoint.x += x
        startingPoint.y += y
    }
}