package org.wse.modelcopilot.util.text2modelparser.sysmlv2


import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser


class PortTest {
    @Test
    fun portDefTest() {
        val parser = TestUtil.getParser("port/portDef.sysml")

        val portNode = parser!!.portDefinition()
        assertEquals("abstract",portNode.definitionPrefix().text)
        assertEquals("testPort", portNode.definition().definitionDeclaration().identification().text)
    }

    @Test
    fun portUsageTest() {
        val parser = TestUtil.getParser("port/portUsage.sysml")

        val portUsageNode = parser!!.portUsage()
        assertEquals("", portUsageNode.occurrenceUsagePrefix().text)
        assertEquals("port", portUsageNode.portUsageKeyword().text)
        val usageNode = portUsageNode.children[2]
        assert(usageNode is SysmlParserParser.UsageContext)
    }

    @Test
    fun portConjugationTest() {
        val parser = TestUtil.getParser("port/portConjugation.sysml")

        val portConjugationNode = parser!!.portUsage()
        assertEquals("port",portConjugationNode.portUsageKeyword().text)
        assertEquals(":~FuelPort",portConjugationNode.usage().usageDeclaration().featureDeclaration().featureSpecializationPart().text)
    }
}