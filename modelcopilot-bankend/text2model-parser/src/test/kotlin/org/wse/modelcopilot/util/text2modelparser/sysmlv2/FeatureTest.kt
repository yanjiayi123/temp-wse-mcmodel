package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class FeatureTest {
    @Test
    fun definedByTest() {
        val parser = TestUtil.getParser("feature/definedBy.sysml")

        val partDefNode = parser!!.partDefinition()
        assertEquals("TestPart", partDefNode.definition().definitionDeclaration().identification().text)
        val partUsageNode = parser.partUsage()
        val featureDeclNode = partUsageNode.usage().usageDeclaration().featureDeclaration()
        assertEquals("testPart", featureDeclNode.identification().text)
        assertEquals("TestPart", featureDeclNode.featureSpecializationPart().featureSpecialization(0).typings().typedBy().featureTyping().text)
    }
}