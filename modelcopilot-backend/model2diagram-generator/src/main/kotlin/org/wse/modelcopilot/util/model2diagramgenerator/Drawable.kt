package org.wse.modelcopilot.util.model2diagramgenerator

import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.MinMax
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic

interface Drawable {

    fun draw(graphic: Graphic)

    fun calculateDimension(stringBounder: StringBounder): XDimension2D

//    fun getPos(graphic: Graphic) : MinMax
}