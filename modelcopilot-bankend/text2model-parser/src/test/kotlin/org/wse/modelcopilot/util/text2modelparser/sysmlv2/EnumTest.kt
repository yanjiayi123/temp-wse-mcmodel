package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumeratedValueContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumerationUsageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext

class EnumTest {
    @Test
    fun enumTest() {
        val parser = TestUtil.getParser("enum/enum.sysml")

        val enumDefinitionNode = parser!!.enumerationDefinition()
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