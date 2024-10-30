package org.wse.modelcopilot.handling.output


class Line(
    /**
     * code in a single line
     */
    private var code: String,
    indentation: Int = 0
){

    init {
        validate()
    }

    companion object{

        private const val INDENT = "    "

        fun emptyLine() : Line = Line(code = System.lineSeparator())

    }

    /**
     * indentation for this line
     */
    var indentation: Int = indentation
        private set

    fun isBlank() : Boolean = code.isBlank()

    fun append(token: String) {
        code += token
        validate()
    }

    fun indent(times: Int = 1) {
        indentation += times
    }

    fun deIndent(times: Int = 1) {
        indentation -= times
        if (indentation < 0) {
            throw IllegalStateException("indentation cannot be less than 0")
        }
    }


    override fun toString(): String {
        return StringBuffer().apply {
            append(padding(indentation))
            append(code)
        }.toString()
    }

    private fun validate() : Boolean = containsLineSeparator()

    private fun containsLineSeparator() : Boolean = code.contains(System.lineSeparator())

    private fun padding(n: Int): String {

        if (n < 0) {
            throw IllegalArgumentException("padding n must be greater than zero")
        }

        return StringBuilder().apply{ repeat(n) { append(INDENT) } }.toString()
    }

}