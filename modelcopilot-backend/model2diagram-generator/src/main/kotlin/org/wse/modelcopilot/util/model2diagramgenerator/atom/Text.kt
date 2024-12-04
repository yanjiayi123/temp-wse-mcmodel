package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.shape.UText
import java.awt.Font

class Text(text : String, fontConfiguration: FontConfiguration) : Shape{
    var text : String
    var fontConfiguration : FontConfiguration

    init {
        this.fontConfiguration = fontConfiguration
        this.text = text
    }

    fun getMyText() : String{
        return this.text
    }

    fun getMyFont() : FontConfiguration {
        return this.fontConfiguration
    }
}