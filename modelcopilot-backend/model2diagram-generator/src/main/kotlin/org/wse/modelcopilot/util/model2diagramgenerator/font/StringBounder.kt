package org.wse.modelcopilot.util.model2diagramgenerator.font

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import java.awt.Font

interface StringBounder {
    fun calculateDimension(font : Font, text : String) : Dimension

    fun getDescent(font : Font, text : String) : Double
}