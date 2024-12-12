package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension

interface withDimension : Drawable {
    fun calculateDimension(stringBounder: StringBounder): Dimension
}