package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.draw.FontConfiguration


class AtomText(text : String, fontConfiguration: FontConfiguration) : Shape{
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