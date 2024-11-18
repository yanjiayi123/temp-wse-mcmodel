package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser

class PartTest {
    @Test
    fun partDefTest() {
        val parser = TestUtil.getParser("part/partDef.sysml")

        val partNode = parser!!.partDefinition()
        assertEquals("testPart", partNode.definition().definitionDeclaration().identification().text)
    }

    @Test
    fun partUsageTest() {
        val parser = TestUtil.getParser("part/partUsage.sysml")

        val partUsageNode = parser!!.partUsage()
        assertEquals("", partUsageNode.occurrenceUsagePrefix().text)
        assertEquals("part", partUsageNode.partUsageKeyword().text)
        val usageNode = partUsageNode.children[2]
        assert(usageNode is SysmlParserParser.UsageContext)
    }
}