package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.GraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension

abstract class GraphicalNotation : GraphicalElement() {
    var elements = mutableListOf<GraphicalElement>()
}