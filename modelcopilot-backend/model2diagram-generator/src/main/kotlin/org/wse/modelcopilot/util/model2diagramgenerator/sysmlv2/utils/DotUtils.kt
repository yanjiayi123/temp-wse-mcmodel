package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import java.util.*

/**
 * Utility class for handling DOT-related operations, such as color formatting, unit conversion, and command retrieval.
 */
class DotUtils {
    companion object {
        private const val DPI = 72.0
        private const val COLOR_MASK = 0xFFFFFF
        private const val HEX_PADDING = "000000"
        private const val HEX_COLOR_LENGTH = 6

        /**
         * Converts a pixel value to inches based on a DPI of 72.
         *
         * @param pixel The pixel value to convert.
         * @return The corresponding inch value formatted as a 6-decimal string.
         */
        fun pixelToInches(pixel: Double): String {
            val inches = pixel / DPI
            return String.format(Locale.US, "%6.6f", inches)
        }

        /**
         * Converts an integer color value into a 6-digit hexadecimal color string.
         *
         * @param color The color as an integer (e.g., 0xRRGGBB).
         * @return The formatted hexadecimal color string (e.g., "#FFFFFF").
         */
        fun formatColor(color: Int): String {
            val maskedColor = color and COLOR_MASK
            val hexString = HEX_PADDING + Integer.toHexString(maskedColor).uppercase(Locale.getDefault())
            val formattedHex = hexString.takeLast(HEX_COLOR_LENGTH)
            return "#$formattedHex"
        }
    }
}