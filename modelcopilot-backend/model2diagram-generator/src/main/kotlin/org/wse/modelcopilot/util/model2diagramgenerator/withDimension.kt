package org.wse.modelcopilot.util.model2diagramgenerator

import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.XDimension2D

interface withDimension : Drawable {
    fun calculateDimension(stringBounder: StringBounder): XDimension2D
}