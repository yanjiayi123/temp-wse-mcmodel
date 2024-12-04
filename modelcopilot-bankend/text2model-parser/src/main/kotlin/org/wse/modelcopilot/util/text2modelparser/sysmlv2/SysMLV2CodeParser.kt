package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser

class SysMLV2CodeParser {
    fun text2Model(sysmlText: String) {
        /*val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val rootNode = parser.root()
        val converter = SysMLV2Converter()
        converter.node2Namespace(rootNode)*/
    }
}