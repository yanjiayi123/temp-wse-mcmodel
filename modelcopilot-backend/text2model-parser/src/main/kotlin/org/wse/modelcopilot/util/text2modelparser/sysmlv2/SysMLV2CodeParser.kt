package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto.SysMLV2ModelDto
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser

class SysMLV2CodeParser {
    fun parse(text: String) : Element? {
        val lexer = SysmlParserLexer(CharStreams.fromString(text))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val visitor = SysmlVisitor()
        val root = parser.root()
        val rootNamespace = visitor.visitRootNamespace(root.rootNamespace())

        // 处理泛化
        visitor.parseSubclassification()

        return rootNamespace
    }

    fun process(path: String, content: String): SysMLV2ModelDto {
        val lexer = SysmlParserLexer(CharStreams.fromString(content))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val visitor = SysmlVisitor()
        val root = parser.root()
        val rootNamespace = visitor.visitRootNamespace(root.rootNamespace())

        // 处理泛化
        visitor.parseSubclassification()

        // 构造json tree
        val jsonRoot = SysMLV2ModelDto(path, "rootNamespace", "Namespace")
        rootNamespace?.let { SysmlParseUtil.constructJsonTree(path, it, jsonRoot) }


        return jsonRoot
    }
}