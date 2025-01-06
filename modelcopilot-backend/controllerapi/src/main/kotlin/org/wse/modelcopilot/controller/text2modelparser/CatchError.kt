package org.wse.modelcopilot.controller.text2modelparser

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto.TextModelDto
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto.TextModelsDto

class CatchError {
    class MyErrorListener : BaseErrorListener() {
        val errors = mutableListOf<String>()
        override fun syntaxError(
            recognizer: Recognizer<*, *>?,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String?,
            e: RecognitionException?
        ) {
            println("Syntax error detected: Line:${line}, error:${msg}")
            errors.add("Line:${line},error:${msg}")
        }
    }

    fun parseFiles(textModelsDto: TextModelsDto): MutableList<List<String>> {
        val files = textModelsDto.files
        val results = mutableListOf<List<String>>()

        files.forEach { file ->
            results.add(parseFile(file))
        }
        return results
    }

    fun parseFile(textModelDto: TextModelDto): List<String> {
        val path = textModelDto.path
        val sysmlText = textModelDto.content.toString()
        val charStream = CharStreams.fromString(sysmlText)
        val lexer = SysmlParserLexer(charStream)
        val tokenStream = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokenStream)
        parser.removeErrorListeners()
        val errorListener = MyErrorListener()
        parser.addErrorListener(errorListener)
        parser.errorHandler=DefaultErrorStrategy()

        //print(sysmlText)
        //print(errorListener.errors.toString())
        // 开始解析
        val root = parser.root()
        println(root.text)

        val results = mutableListOf<String>()
        if (errorListener.errors.isNotEmpty()) {
            val errorMessages = errorListener.errors.joinToString("\n")
            results.add("文件$path 出现错误，错误如下：\n$errorMessages")
        } else {
            //results.add("文件$path 编译成功")
        }
        return results

        // 捕捉解析错误
    }
}