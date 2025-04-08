package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import java.util.*

/**
 * Utility object for common string operations, such as case conversion, trimming,
 * and checking if a string is empty.
 */
object StringUtils {

    /**
     * Converts a string to lowercase.
     *
     * @param s The input string.
     * @return The lowercase version of the string.
     */
    fun goLowerCase(s: String): String {
        return s.lowercase()
    }

    /**
     * Checks if a string is not empty (not null and contains non-whitespace characters).
     *
     * @param s The input string.
     * @return True if the string is not empty, false otherwise.
     */
    fun isNotEmpty(s: CharSequence?): Boolean {
        return !StringUtils.isEmpty(s)
    }

    /**
     * Checks if a list of strings is not empty.
     *
     * @param input The input list.
     * @return True if the list is not null and contains at least one element, false otherwise.
     */
    fun isNotEmpty(input: List<CharSequence?>?): Boolean {
        return input != null && input.isNotEmpty()
    }

    /**
     * Checks if a string is empty (null or only contains whitespace characters).
     *
     * @param s The input string.
     * @return True if the string is empty, false otherwise.
     */
    private fun isEmpty(s: CharSequence?): Boolean {
        if (s == null) return true
        val length = s.length
        if (length == 0) return true
        for (i in 0 until length) {
            if (!StringUtils.isSpaceOrTabOrNull(s[i])) return false
        }
        return true
    }

    /**
     * Checks if a character is a space, tab, or other whitespace character.
     *
     * @param c The character to check.
     * @return True if the character is a whitespace character, false otherwise.
     */
    private fun isSpaceOrTabOrNull(c: Char): Boolean {
        return c == ' ' || c == '\t' || c == '\r' || c == '\n' || c == '\u0000'
    }

    /**
     * Converts an integer color value to a hexadecimal string in the format "#000000".
     *
     * @param color The color integer value.
     * @return A hex color string representation.
     */
    fun sharp000000(color: Int): String {
        val v = 0xFFFFFF and color
        var s = "000000" + Integer.toHexString(v).uppercase(Locale.getDefault())
        s = s.substring(s.length - 6)
        return "#$s"
    }
}
