package org.wse.modelcopilot.util.diagrambase.diagram.atom.font

import java.awt.Font

/**
 * Configures the font for text rendering.
 *
 * @param font the font to be used.
 */
class FontConfiguration(var font: Font) {
    companion object {
        /**
         * Returns the default font configuration (SansSerif, plain, size 14).
         */
        fun default(): FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 14))
        }

        /**
         * Returns an italic font configuration for the specified font size.
         */
        fun italic(fontSize: Int): FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.ITALIC, fontSize))
        }

        /**
         * Returns the default font configuration with a custom font size.
         */
        fun default(fontSize: Int): FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, fontSize))
        }

        /**
         * Returns a bold font configuration for the specified font size.
         */
        fun bold(fontSize: Int): FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.BOLD, fontSize))
        }

        /**
         * Returns a bold italic font configuration for the specified font size.
         */
        fun linkTag() : FontConfiguration {
            return FontConfiguration(Font("SansSerif", Font.PLAIN, 10))
        }
    }
}