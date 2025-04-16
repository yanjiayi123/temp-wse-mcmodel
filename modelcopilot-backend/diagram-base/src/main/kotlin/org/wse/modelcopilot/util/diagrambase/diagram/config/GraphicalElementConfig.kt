package org.wse.modelcopilot.util.diagrambase.diagram.config

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style

object GraphicalElementConfig {
    val defaultStartingPoint: MCPoint = MCPoint.ZERO
    val defaultLayer: Int = 0
    val defaultVisibale: Boolean = true
    val defaultStyle: Style = Style.default()
}