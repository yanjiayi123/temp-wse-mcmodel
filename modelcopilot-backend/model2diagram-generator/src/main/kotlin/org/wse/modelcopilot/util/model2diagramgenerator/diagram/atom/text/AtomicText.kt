package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape.Shape
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.enum.ShapeType

/**
 * all text in diagram
 */
class AtomicText(var text: String,
                 var font: FontConfiguration = FontConfiguration.default()
) : Shape() {

    override fun getShape(): ShapeType {
        return ShapeType.RECTANGLE
    }

}