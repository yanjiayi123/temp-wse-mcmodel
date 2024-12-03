package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.antlr.v4.runtime.*
import java.io.File
import org.junit.jupiter.api.Test
import java.io.IOException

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
}

fun findAllSysMLFiles(dir: File): List<File> {
    val files = mutableListOf<File>()
    if (dir.isDirectory) {
        for (file in dir.listFiles() ?: emptyArray()) {
            files.addAll(findAllSysMLFiles(file))
        }
    } else if (dir.isFile && dir.name.endsWith(".sysml")) {
        files.add(dir)
    }
    return files
}

class ParseException(message: String) : Exception(message)
class RealExampleTest {
    @Test
    fun main() {

        val rootDir = File(RealExampleTest::class.java.classLoader.getResource("real")!!.path )
        val files = findAllSysMLFiles(rootDir)

        if (files.isEmpty()) {
            println("No .sysml files found.")
            return
        }

        for (file in files) {
            println("Parsing file: ${file.name}")
            try {
                val inputStream = CharStreams.fromFileName(file.absolutePath)
                val lexer = SysmlParserLexer(inputStream)
                val tokenStream = CommonTokenStream(lexer)
                val parser = SysmlParserParser(tokenStream)
                parser.removeErrorListeners()
                parser.addErrorListener(MyErrorListener())
                parser.root()
                println("File ${file.name} parsed successfully.")
            } catch (e: ParseException) {
                println("Error parsing file ${file.name}:")
                println(e.message)
            } catch (e: IOException) {
                println("Error reading file ${file.name}:")
                println(e.message)
            }
        }
    }
}