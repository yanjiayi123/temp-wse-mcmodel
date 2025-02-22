package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class ItemTest {
    @Test
    fun itemDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/item/itemDef.sysml")

        val root = parser!!.rootNamespace()
        val itemDefNode = root.packageBodyElement(0).packageMember().definitionElement().itemDefinition()
        assertEquals("itemDef", itemDefNode.definition().definitionDeclaration().identification().text)
        val itemUsageNode = root.packageBodyElement(1).packageMember().usageElement().occurrenceUsageElement().structureUsageElement().itemUsage()
        assertEquals("itemUsage", itemUsageNode.usage().usageDeclaration().featureDeclaration().identification().text)
    }

    @Test
    fun itemUsageTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/item/itemUsage.sysml")

        val itemUsageNode = parser!!.itemUsage()
        assertEquals("test", itemUsageNode.usage().usageDeclaration().featureDeclaration().identification().text)
    }
}