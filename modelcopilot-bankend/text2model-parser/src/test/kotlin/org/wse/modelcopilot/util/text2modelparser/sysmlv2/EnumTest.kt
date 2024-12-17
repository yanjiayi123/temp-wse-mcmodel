package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumeratedValueContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumerationUsageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext
import java.nio.file.Files
import java.nio.file.Paths

class EnumTest {
    @Test
    fun partUsageTest() {
        val resource = javaClass.classLoader.getResource("enum.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val enumDefinitionNode = parser.enumerationDefinition()
        val enumBodyNode = enumDefinitionNode.children[2]
        val enumList = arrayOf("green;", "yellow;", "red;")
        for (i in enumList.indices) {
            val enumUsageMemberNode = enumBodyNode.getChild(i + 1)
            assert(enumUsageMemberNode is EnumerationUsageMemberContext)
            val enumValueNode = enumUsageMemberNode.getChild(1)
            assert(enumValueNode is EnumeratedValueContext)
            assertEquals("enum", enumValueNode.getChild(0).text)
            val usageNode = enumValueNode.getChild(1)
            assert(usageNode is UsageContext)
            assertEquals(enumList[i], usageNode.text)
        }
    }
}