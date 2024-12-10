package org.wse.modelcopilot.handling.output

import java.nio.file.Files
import java.nio.file.Paths

/**
 * this is used to write model element class
 */
class Lines(
    val dirToSave: String? = null,
    val fileName: String? = null,
    val fileSuffix: String? = null
) {


    private val buffer: MutableList<Line> = mutableListOf()

    private var lineIndentation = 0

    fun addStatement(statement: Line) {
        add(statement)
    }

    fun block(startToken: String = "{", endToken: String="}", indentention: Int = 1, lineSeparatorAtLast: Boolean = true,expression: () -> Any){

        append(startToken)

        indented(indentention, expression)

        if (lineSeparatorAtLast)
            add(Line(endToken))
    }


    fun append(token: String) {
        if (buffer.isEmpty())
            add(Line(token))
        else{
            val lastLine =  buffer[buffer.lastIndex]
            if (lastLine.isBlank()) lastLine.append(token)
            else lastLine.append(if (token.startsWith(" ")) token else " $token")
        }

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
        buffer.add(line.apply { indent(lineIndentation) })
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

    fun addSingleLineWithStartToken(startToken: String, line: String) {
        add(Line("$startToken $line"))
    }

    fun addLinesWithStartToken(startTokenAtBegin: String, startTokenInMiddle: String, startTokenAtEnd: String, lines: List<String>) {
        block(startToken = startTokenAtBegin, endToken = startTokenAtEnd, indentention = 0) {
            lines.forEach { line->
                addSingleLineWithStartToken(startTokenInMiddle, line)
            }
        }
    }

    fun size() : Int = buffer.size

    /**
     * sub lines fromIndex (include) toIndex(exclude)
     */
    fun subLines(fromIndex: Int, toIndex: Int) = buffer.subList(fromIndex, toIndex).toList()


    fun writeToFile(){
        if (dirToSave != null && fileName != null && fileSuffix != null){
            val dirPath = Paths.get(dirToSave)
            if (Files.notExists(dirPath))
                Files.createDirectories(dirPath)

            val file = Files.createFile(Paths.get(dirToSave, "$fileName$fileSuffix"))
            Files.write(file, toString().toByteArray())
        }else{
            throw IllegalStateException("Cannot write to file if dirToSave or fileName or fileSuffix is null")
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