package org.wse.modelcopilot.util.text2modelparser.text2mcmodel

import java.nio.file.Files
import java.nio.file.Paths
import org.antlr.v4.runtime.*
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.mcmodel.ElementIDProviderUUID
import org.wse.modelcopilot.util.text2modelparser.text2mcmodel.kerml.KermlMCModelBuilder
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCNamespace

object TestUtil {
    fun getKermlAST(path: String) : MCNamespace {
        val resource = this::class.java.classLoader.getResource(path)
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val lexer = KerMLParserLexer(CharStreams.fromString(text))
        val tokens = CommonTokenStream(lexer)
        val parser = KerMLParserParser(tokens)

        val parseContext = ParseContext(ElementIDProviderUUID())
        val visitor = KermlMCModelBuilder(parseContext)
        val ast = visitor.visit(parser.rootNamespace()) as MCNamespace

        return ast
    }
}