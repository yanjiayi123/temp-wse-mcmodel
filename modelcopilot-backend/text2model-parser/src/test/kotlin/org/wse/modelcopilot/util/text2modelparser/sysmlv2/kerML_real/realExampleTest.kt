package org.wse.modelcopilot.util.text2modelparser.sysmlv2.kerML_real

import org.antlr.v4.runtime.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser
import java.nio.file.Files
import java.nio.file.Paths

class RealExampleTest {
    @Test
    fun main() {
        val resourcePath = Paths.get(javaClass.classLoader.getResource("KerML/real")!!.toURI())
        Files.walk(resourcePath).use { paths ->
            paths.filter { Files.isRegularFile(it) }.forEach { filePath ->
                val relativePath = resourcePath.relativize(filePath).toString().replace("\\", "/")
                val resource = javaClass.classLoader.getResource("KerML/real/$relativePath")
                val file = Paths.get(resource.toURI())
                val kermlText = Files.readString(file)
                val lexer = KerMLParserLexer(CharStreams.fromString(kermlText))
                val tokens = CommonTokenStream(lexer)
                val parser = KerMLParserParser(tokens)
                parser.removeErrorListeners()
                parser.addErrorListener(MyErrorListener())
                try {
                    parser!!.root()
                }
                catch (e: MyErrorListener.ParseException) {
                    fail("Error parsing file $relativePath \nError message : ${e.message}")
                }
            }
        }
    }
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