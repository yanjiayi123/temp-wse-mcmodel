package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumeratedValueContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.EnumerationUsageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.UsageContext
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class EnumTest {
    @Test
    fun enumTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/enum/enum.sysml")

        val enumDefinitionNode = parser!!.enumerationDefinition()
        assertEquals("TrafficLightColor", enumDefinitionNode.definitionDeclaration().identification().text)
        val enumUsageList = enumDefinitionNode.enumerationBody().enumerationUsageMember()
        assertEquals("green", enumUsageList[0].enumeratedValue().usage().usageDeclaration().text)
        assertEquals("yellow", enumUsageList[1].enumeratedValue().usage().usageDeclaration().text)
        assertEquals("red", enumUsageList[2].enumeratedValue().usage().usageDeclaration().text)
    }
}