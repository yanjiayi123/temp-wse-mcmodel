package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Line
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.LineNotation
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity.Extremity

class Link(line: Line, extremity: Extremity): LineNotation() {
    init {
        elements.add(line)
        elements.add(extremity)
    }
}