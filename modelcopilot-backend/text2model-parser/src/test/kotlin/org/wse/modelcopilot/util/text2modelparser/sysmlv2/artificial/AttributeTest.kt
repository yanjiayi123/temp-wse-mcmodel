package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class AttributeTest {
    @Test
    fun attributeDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/attribute/attributeDef.sysml")

        val attributeDefNode = parser!!.attributeDefinition()
        assertEquals("test", attributeDefNode.definition().definitionDeclaration().identification().text)
    }

    @Test
    fun attributeUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/attribute/attributeUsage.sysml")

        val attributeUsageNode = parser!!.attributeUsage()
        assertEquals("test", attributeUsageNode.usage().usageDeclaration().featureDeclaration().identification().text)
    }
}