package org.wse.modelcopilot.util.model2diagramgenerator.font

import java.awt.Color
import java.awt.Font

class FontConfiguration(font: Font, color: Color) {
    var font : Font
    var color : Color
    private var style = 0

    init {
        this.font = font
        this.color = color
    }

    companion object {
        fun default() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14), Color.BLACK)
        }

        fun stereo(fontSize: Int) : FontConfiguration {
            val config = FontConfiguration(Font("SansSerif", Font.ITALIC, fontSize), Color.BLACK)
            config.setStyle(Font.ITALIC)
            return config
        }

        fun default(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize), Color.BLACK)
        }

        fun bold(fontSize : Int) : FontConfiguration {
            val config = FontConfiguration(Font("SansSerif", Font.BOLD, fontSize), Color.BLACK)
            config.setStyle(Font.BOLD)
            return config
        }
    }

    fun setStyle(style: Int) {
        this.style = style
    }

    fun getStyle() : Int {
        return style
    }
}