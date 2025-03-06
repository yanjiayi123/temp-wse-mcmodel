package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import java.io.File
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

        /**
         * Retrieves the command array required to execute the DOT utility.
         *
         * @return An array containing the command and arguments.
         */
        fun getCommand(): Array<String?> {
            val result = arrayOfNulls<String>(2)
            result[0] = searchDotExe().absolutePath
            // TODO: Logic needs to be refined; determine the exact command parameters needed.
            result[1] = "-Tsvg"
            return result
        }

        /**
         * Searches for the DOT executable file based on the configured environment.
         *
         * @return A File object pointing to the DOT executable.
         */
        private fun searchDotExe(): File {
            val getenv = Config.getGraphicEnv()
            return File(getenv)
        }

        /**
         * Retrieves the Graphviz DOT environment variable, handling different system property sources.
         *
         * @return The path to the Graphviz DOT executable, or null if not found.
         */
        fun getenvGraphvizDot(): String? {
            val env = System.getProperty("GRAPHVIZ_DOT")
            if (StringUtils.isNotEmpty(env)) return StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(env)
            val getenv = System.getenv("GRAPHVIZ_DOT")
            return if (StringUtils.isNotEmpty(getenv)) StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(getenv) else null
        }
    }
}
