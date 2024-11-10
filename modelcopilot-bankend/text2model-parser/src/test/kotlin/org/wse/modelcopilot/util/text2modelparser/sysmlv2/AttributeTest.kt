package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import java.nio.file.Files
import java.nio.file.Paths

class AttributeTest {
    @Test
    fun attributeDefTest() {
        val resource = javaClass.classLoader.getResource("attribute/attributeDef.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val attributeDefNode = parser.attributeDefinition()
        assertEquals("test", attributeDefNode.definition().definitionDeclaration().identification().text)
    }
}