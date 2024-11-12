package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext
import java.nio.file.Files
import java.nio.file.Paths

class PartUsageTest {
    @Test
    fun partUsageTest() {
        val parser = TestUtil.getParser("part/partUsage.sysml")

        val partUsageNode = parser!!.partUsage()
        assertEquals("", partUsageNode.occurrenceUsagePrefix().text)
        assertEquals("part", partUsageNode.partUsageKeyword().text)
        val usageNode = partUsageNode.children[2]
        assert(usageNode is UsageContext)
    }
}