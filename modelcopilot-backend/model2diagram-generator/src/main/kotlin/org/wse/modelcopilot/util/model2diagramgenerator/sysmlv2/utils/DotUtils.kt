package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import java.util.*

/**
 * Utility class for handling DOT-related operations, such as color formatting, unit conversion, and command retrieval.
 */
class DotUtils {
    companion object {
        /**
         * Converts pixel values to inches based on a 72 DPI scale.
         *
         * @param pixel The pixel value to convert.
         * @return The corresponding inch value formatted as a string.
         */
        fun pixelToInches(pixel: Double): String {
            val v = pixel / 72.0
            return String.format(Locale.US, "%6.6f", v)
        }

        /**
         * Formats an integer color value into a hexadecimal color string.
         *
         * @param color The color integer value.
         * @return A string representing the color in hex format (e.g., "#FFFFFF").
         */
        fun formatColor(color: Int): String {
            val v = 0xFFFFFF and color
            var s = "000000" + Integer.toHexString(v).uppercase(Locale.getDefault())
            s = s.substring(s.length - 6)
            return "#$s"
        }

    }
}
