package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.GraphicalElement

abstract class CompositeGraphicalElement : GraphicalElement(){
    var elements = mutableListOf<GraphicalElement>()
}