package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import java.nio.file.Files
import java.nio.file.Paths
import javax.xml.transform.ErrorListener

class TestUtil {
    companion object {
        /**
         * Get a parser for parsing the specified test case
         * @param path path of test case
         * @return sysml parser
         */
        fun getParser(path: String): SysmlParserParser? {
            val resource = TestUtil::class.java.classLoader.getResource(path)
            if (resource != null) {
                try {
                    val file = Paths.get(resource.toURI())
                    val sysmlText = Files.readString(file)

                    val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
                    val tokens = CommonTokenStream(lexer)
                    val parser = SysmlParserParser(tokens)
                    parser.removeErrorListeners()
                    parser.addErrorListener(MyErrorListener())
                    return parser
                } catch (e: Exception) {
                    println("Error reading file: ${e.message}")
                    return null
                }
            } else {
                println("Resource not found: $path")
                return null
            }
        }
        /**
         * A custom error listener that allows syntax parsing to throw an exception directly when an error is encountered
         */
        class MyErrorListener : BaseErrorListener() {
            override fun syntaxError(
                recognizer: Recognizer<*, *>?,
                offendingSymbol: Any?,
                line: Int,
                charPositionInLine: Int,
                msg: String?,
                e: RecognitionException?
            ) {
                throw ParseException("Line $line:$charPositionInLine $msg")
            }
            class ParseException(message: String) : Exception(message)
        }
    }
}