package org.wse.modelcopilot.handling

/**
 * this is used to write model element class
 */
class Lines {


    private val buffer: MutableList<Line> = mutableListOf()

    private var lineIndentation = 0

    fun addStatement(statement: Line) {
        add(statement)
    }

    fun block(indentention: Int = 1, expression: () -> Any){

        append(" {")
        add(Line.emptyLine())

        indented(indentention, expression)

        add(Line.emptyLine())
        add(Line("}"))
    }


    fun append(token: String) {
        if (buffer.isEmpty())
            add(Line(token))
        else
            buffer[buffer.lastIndex].append(token)
    }


    fun indented(times: Int = 1, expression: () -> Any){
        indent(times)

        expression.invoke()

        deindent(times)
    }

    fun indent(times: Int = 1) {
        lineIndentation += times
    }

    fun deindent(times: Int = 1) {
        lineIndentation -= times
        if (lineIndentation < 0) {
            throw IllegalStateException("lineIndentation cannot be less than 0")
        }
    }

    fun add(other: Lines){
        other.buffer.forEach{l -> this.add(l)}
    }

    fun add(line: Line) {
        buffer.add(line.apply { indentation + lineIndentation })
    }

    fun addEmptyLine(times: Int = 1) {
        if (times < 1)
            throw IllegalArgumentException("times must be >= 1")

        if (times == 1)
            add(Line.emptyLine())
        else
            repeat(times){
                add(Line.emptyLine())
            }
    }

    override fun toString(): String {
        return StringBuffer().apply {
            buffer.forEach {l->
                append(l.toString())
                append(System.lineSeparator())
            }
        }.toString()
    }


}