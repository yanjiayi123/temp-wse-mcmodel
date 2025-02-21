package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class VariantTest {
    @Test
    fun variantUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/variant/variantUsage.sysml")

        val variantUsageList = parser!!.partDefinition().definition().definitionBody().definitionBodyItem()
        assertEquals(2, variantUsageList.size)
        assertEquals("manual", variantUsageList[0].variantUsageMember().variantUsageElement().partUsage().usage().usageDeclaration().featureDeclaration().identification().text)
    }

    @Test
    fun variantReferenceTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/variant/variantReference.sysml")

        val root = parser!!.root()
        val partDefNode = root.rootNamespace().packageBodyElement(2).packageMember().definitionElement().partDefinition()
        val outerPartUsageNode = partDefNode.definition().definitionBody().definitionBodyItem(0).occurrenceUsageMember().occurrenceUsageElement().structureUsageElement().partUsage()
        assertEquals("variation", outerPartUsageNode.occurrenceUsagePrefix().basicUsagePrefix().refPrefix().text)
        val variantUsageList = outerPartUsageNode.usage().usageCompletion().usageBody().definitionBody().definitionBodyItem()
        assertEquals(2, variantUsageList.size)
        assertEquals("smallEngine", variantUsageList[0].variantUsageMember().variantUsageElement().variantReference().ownedReferenceSubsetting().qualifiedName().text)
    }
}