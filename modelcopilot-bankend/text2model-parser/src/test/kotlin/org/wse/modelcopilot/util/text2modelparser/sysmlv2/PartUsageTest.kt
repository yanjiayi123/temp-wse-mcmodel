package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PartUsageContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext
import java.nio.file.Files
import java.nio.file.Paths

class PartUsageTest {
    @Test
    fun partUsageTest() {
        val resource = javaClass.classLoader.getResource("partUsage.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val partUsageNode = parser.partUsage()
        if (partUsageNode is PartUsageContext) {
            assertEquals("", partUsageNode.occurrenceUsagePrefix().text)
            assertEquals("part", partUsageNode.partUsageKeyword().text)
            val usageNode = partUsageNode.children[2]
            assert(usageNode is UsageContext)
        }
    }
}