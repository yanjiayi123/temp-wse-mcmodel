package org.wse.modelcopilot.util.model2diagramgenerator.font

import net.sourceforge.plantuml.klimt.font.FontParam
import java.awt.Color
import java.awt.Font

class FontConfiguration(font: Font, color: Color) {
    var font : Font
    var color : Color

    init {
        this.font = font
        this.color = color
    }

    companion object {
        fun default() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14), Color.BLACK)
        }

        fun stereo(fontSize: Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.ITALIC, fontSize), Color.BLACK)
        }

        fun default(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize), Color.BLACK)
        }
    }
}