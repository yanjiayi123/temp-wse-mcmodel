package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension

interface WithDimension : Drawable {
    fun calculateDimension(stringBounder: StringBounder): Dimension
}