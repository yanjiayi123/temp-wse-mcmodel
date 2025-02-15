package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font

import java.awt.Font

/**
 * Set text font
 */

class FontConfiguration(var font: Font) {
    companion object {
        //Default font
        fun default() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14))
        }

        //Italics, for stereo, etc
        fun italic(fontSize: Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.ITALIC, fontSize))
        }

        //Default font, allowing the size to be set
        fun default(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize))
        }

        //Bold font
        fun bold(fontSize : Int) : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.BOLD, fontSize))
        }
    }
}