package org.wse.modelcopilot.util.diagrambase.diagram.config

import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style

class GraphicalElementConfig {
    companion object {
        val defaultStartingPoint = MCPoint.zero()
        val defaultLayer = 0
        val defaultVisibale = true
        val defaultStyle = Style.default()
    }
}