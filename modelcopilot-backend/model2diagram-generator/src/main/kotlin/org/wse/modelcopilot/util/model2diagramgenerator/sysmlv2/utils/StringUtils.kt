package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils

import java.util.*

object StringUtils {
    fun goUpperCase(s: String): String {
        return s.uppercase()
    }

    fun goLowerCase(s: String): String {
        return s.lowercase()
    }

    fun eventuallyRemoveStartingAndEndingDoubleQuote(s: String?, format: String): String? {
        if (s == null) return null
        if (format.contains("\"") && s.length > 1 && isDoubleQuote(s[0])
            && isDoubleQuote(s[s.length - 1])
        ) return s.substring(1, s.length - 1)
        if (format.contains("(") && s.startsWith("(") && s.endsWith(")")) return s.substring(1, s.length - 1)
        if (format.contains("[") && s.startsWith("[") && s.endsWith("]")) return s.substring(1, s.length - 1)
        return if (format.contains(":") && s.startsWith(":") && s.endsWith(":")) s.substring(1, s.length - 1) else s
    }

    fun eventuallyRemoveStartingAndEndingDoubleQuote(s: String?): String? {
        return if (s == null) s else StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(s, "\"([:")
    }

    private fun isDoubleQuote(c: Char): Boolean {
        return c == '\"' || c == '\u201c' || c == '\u201d' || c == '\u00ab' || c == '\u00bb'
    }

    fun isNotEmpty(s: CharSequence?): Boolean {
        return !StringUtils.isEmpty(s)
    }

    fun isNotEmpty(input: List<CharSequence?>?): Boolean {
        return input != null && input.size > 0
    }

    fun isEmpty(s: CharSequence?): Boolean {
        if (s == null) return true
        val length = s.length
        if (length == 0) return true
        for (i in 0 until length) {
            if (!StringUtils.isSpaceOrTabOrNull(s[i])) return false
        }
        return true
    }

    fun capitalize(s: String): String {
        return s.substring(0, 1).uppercase(Locale.getDefault()) + s.substring(1).lowercase(Locale.getDefault())
    }

    fun trinNoTrace(s: CharSequence): String {
        return s.toString().trim { it <= ' ' }
    }

    private fun isSpaceOrTabOrNull(c: Char): Boolean {
        return c == ' ' || c == '\t' || c == '\r' || c == '\n' || c == '\u0000'
    }

    fun sharp000000(color: Int): String {
        val v = 0xFFFFFF and color
        var s = "000000" + Integer.toHexString(v).uppercase(Locale.getDefault())
        s = s.substring(s.length - 6)
        return "#$s"
    }
}