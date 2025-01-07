package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class AttributeTestTest {
    @Test
    fun attributeDefTest() {
        val parser = TestUtil.getParser("artificial/attribute/attributeDef.sysml")

        val attributeDefNode = parser!!.attributeDefinition()
        assertEquals("test", attributeDefNode.definition().definitionDeclaration().identification().text)
    }

    @Test
    fun attributeUsageTest() {
        val parser = TestUtil.getParser("artificial/attribute/attributeUsage.sysml")

        val attributeUsageNode = parser!!.attributeUsage()
        assertEquals("test", attributeUsageNode.usage().usageDeclaration().featureDeclaration().identification().text)
    }
}