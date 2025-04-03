package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import java.nio.file.Files
import java.nio.file.Paths

object TestUtil {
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

    fun parseSysmlProject(path: String) : List<Element> {
        val resourcePath = Paths.get(javaClass.classLoader.getResource(path)!!.toURI())
        val codeFileList = mutableListOf<ModelCodeFile>()

        Files.list(resourcePath).forEach { filePath ->
            if (Files.isRegularFile(filePath)) {
                codeFileList.add(SysMLV2File(Files.readString(filePath), filePath.toString()))
            }
        }

        val scope = Scope()
        ParseUtil.parseLibrary(scope)
        val parser = ModelCodeParser()
        return parser.resolveProject(codeFileList, scope)
    }

    fun parseSysmlFile(path: String, withLibrary: Boolean = true) : Element?{
        val text = Files.readString(Paths.get(javaClass.classLoader.getResource(path)!!.toURI()))
        val codeFile = SysMLV2File(text, path.split("/").last())

        val scope = Scope()
        if (withLibrary) {
            ParseUtil.parseLibrary(scope)
        }
        val parser = ModelCodeParser()
        return parser.resolveSingleFile(codeFile, mutableListOf(), scope)
    }

    fun parseKermlFile(path: String, withLibrary: Boolean = true) : Element?{
        val text = Files.readString(Paths.get(javaClass.classLoader.getResource(path)!!.toURI()))
        val codeFile = KerMLFile(text, path.split("/").last())

        val scope = Scope()
        if (withLibrary) {
            ParseUtil.parseLibrary(scope)
        }
        val parser = ModelCodeParser()
        return parser.resolveSingleFile(codeFile, mutableListOf(), scope)
    }
}