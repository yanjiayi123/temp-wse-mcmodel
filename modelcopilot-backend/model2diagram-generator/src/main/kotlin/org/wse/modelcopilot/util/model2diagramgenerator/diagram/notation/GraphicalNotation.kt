package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.GraphicalElement

abstract class GraphicalNotation : GraphicalElement() {
    var elements = mutableListOf<GraphicalElement>()
}