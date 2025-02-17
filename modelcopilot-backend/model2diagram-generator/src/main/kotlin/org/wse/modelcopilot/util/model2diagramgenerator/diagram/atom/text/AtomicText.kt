package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Shape

/**
 * all text in diagram
 */
class AtomicText(var text: String,
                 var font: FontConfiguration = FontConfiguration.default()
) : Shape()