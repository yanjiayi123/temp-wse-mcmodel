package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font

import java.awt.Font

class FontConfiguration(var font: Font) {
    companion object {
        fun default() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14))
        }

        fun italic(fontSize: Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.ITALIC, fontSize))
        }

        fun default(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize))
        }

        fun bold(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.BOLD, fontSize))
        }
    }
}