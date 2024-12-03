package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.shape.UText

class Text(text : String, fontConfiguration: FontConfiguration) : Shape{
    var uText : UText

    init {
        uText = UText.build(text, fontConfiguration)
    }

    override fun getShape(): UShape {
        return uText
    }
}