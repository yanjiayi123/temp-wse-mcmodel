package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser

class SysMLV2CodeParser {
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

    fun parse(text: String) : Element? {
        val lexer = SysmlParserLexer(CharStreams.fromString(text))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val visitor = SysmlVisitor()
        parser.removeErrorListeners()
        val errorListener = MyErrorListener()
        parser.addErrorListener(errorListener)
        parser.errorHandler= DefaultErrorStrategy()
        val root = parser.root()
        if (errorListener.errors.isNotEmpty()){
            val errorMessages = errorListener.errors.joinToString("\n")
            throw Exception(errorMessages)
        }
        val rootNamespace = visitor.visitRootNamespace(root.rootNamespace())
        // 后处理
        visitor.process()

        return rootNamespace
    }
}