package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import java.util.*

/**
 * Utility object for common string operations, such as case conversion, trimming,
 * and checking if a string is empty.
 */
object StringUtils {
    /**
     * Converts a string to uppercase.
     *
     * @param s The input string.
     * @return The uppercase version of the string.
     */
    fun goUpperCase(s: String): String {
        return s.uppercase()
    }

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
     * Removes starting and ending quotes or specified characters from a string.
     *
     * @param s The input string.
     * @param format A string containing characters to be removed if they enclose the input string.
     * @return The trimmed string without enclosing characters.
     */
    fun eventuallyRemoveStartingAndEndingDoubleQuote(s: String?, format: String): String? {
        if (s == null) return null
        if (format.contains("\"") && s.length > 1 && isDoubleQuote(s[0])
            && isDoubleQuote(s[s.length - 1])
        ) return s.substring(1, s.length - 1)
        if (format.contains("(") && s.startsWith("(") && s.endsWith(")")) return s.substring(1, s.length - 1)
        if (format.contains("[") && s.startsWith("[") && s.endsWith("]")) return s.substring(1, s.length - 1)
        return if (format.contains(":") && s.startsWith(":") && s.endsWith(":")) s.substring(1, s.length - 1) else s
    }

    /**
     * Removes surrounding quotes or specific characters from a string, using a default format.
     *
     * @param s The input string.
     * @return The trimmed string.
     */
    fun eventuallyRemoveStartingAndEndingDoubleQuote(s: String?): String? {
        return if (s == null) s else StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(s, "\"([:")
    }

    /**
     * Checks if a character is a type of double quote.
     *
     * @param c The character to check.
     * @return True if the character is a double quote, false otherwise.
     */
    private fun isDoubleQuote(c: Char): Boolean {
        return c == '"' || c == '\u201c' || c == '\u201d' || c == '\u00ab' || c == '\u00bb'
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
    fun isEmpty(s: CharSequence?): Boolean {
        if (s == null) return true
        val length = s.length
        if (length == 0) return true
        for (i in 0 until length) {
            if (!StringUtils.isSpaceOrTabOrNull(s[i])) return false
        }
        return true
    }

    /**
     * Capitalizes the first letter of a string.
     *
     * @param s The input string.
     * @return The capitalized string.
     */
    fun capitalize(s: String): String {
        return s.substring(0, 1).uppercase(Locale.getDefault()) + s.substring(1).lowercase(Locale.getDefault())
    }

    /**
     * Trims leading and trailing spaces from a string.
     *
     * @param s The input character sequence.
     * @return The trimmed string.
     */
    fun trinNoTrace(s: CharSequence): String {
        return s.toString().trim { it <= ' ' }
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
