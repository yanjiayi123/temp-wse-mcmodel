package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement

abstract class CompositeGraphicalElement : GraphicalElement(){
    var elements = mutableListOf<GraphicalElement>()

    open fun build() {

    }
}