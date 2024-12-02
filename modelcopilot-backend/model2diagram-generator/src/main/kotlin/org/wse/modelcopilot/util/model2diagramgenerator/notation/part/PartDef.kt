package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColorSimple
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Shape
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import java.awt.Color

class PartDef() : Drawable {
    private val shape: Shape

    init {
        shape = Ellipse(87.8, 33.0, 0.0, 0.0)
    }

    override fun draw(graphic: Graphic) {

        graphic.apply(HColorSimple.create(Color(24, 24, 24)))
        graphic.apply(HColorSimple.create(Color(241, 241, 241)).bg())
        graphic.apply(UTranslate(175.0, 248.5)).drawShape(shape)
    }
}
