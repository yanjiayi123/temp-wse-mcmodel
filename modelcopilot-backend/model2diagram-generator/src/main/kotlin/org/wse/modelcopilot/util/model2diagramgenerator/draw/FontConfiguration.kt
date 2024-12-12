package org.wse.modelcopilot.util.model2diagramgenerator.draw

import java.awt.Color
import java.awt.Font

class FontConfiguration(font: Font, color: Color) {
    private var font : Font
    private var color : Color

    init {
        this.font = font
        this.color = color
    }

    companion object {
        fun default() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14), Color.BLACK)
        }

        fun default(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize), Color.BLACK)
        }
    }
}