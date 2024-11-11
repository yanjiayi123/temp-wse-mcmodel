package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import java.nio.file.Files
import java.nio.file.Paths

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
                    return SysmlParserParser(tokens)
                } catch (e: Exception) {
                    println("Error reading file: ${e.message}")
                    return null
                }
            } else {
                println("Resource not found: $path")
                return null
            }
        }
    }
}