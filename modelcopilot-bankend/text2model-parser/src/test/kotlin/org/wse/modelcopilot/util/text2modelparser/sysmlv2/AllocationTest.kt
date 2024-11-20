package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class AllocationTest {
    @Test
    fun allocationDefTest() {
        val parser = TestUtil.getParser("allocation/allocationDef.txt")

        val defNode = parser!!.allocationDefinition()
        assertEquals("abstract", defNode.occurrenceDefinitionPrefix().text)
        assertEquals("allocationTest;", defNode.definition().text)
    }

    @Test
    fun allocationUsageTest() {
        val parser = TestUtil.getParser("allocation/allocationUsage.txt")

        var usageNode = parser!!.allocationUsage()
        var usageDeclarationNode = usageNode.allocationUsageDeclaration()
        assertNotNull(usageDeclarationNode.allocateKeyword())
        assertEquals("atob", usageDeclarationNode.connectorPart().text)
        usageNode = usageNode.usageBody()
            .definitionBody()
            .definitionBodyItem()[0]
            .occurrenceUsageMember()
            .occurrenceUsageElement()
            .structureUsageElement()
            .allocationUsage()
        assertEquals("abstract", usageNode.occurrenceUsagePrefix().text)
        usageDeclarationNode = usageNode.allocationUsageDeclaration()
        assertNotNull(usageDeclarationNode.allocationUsageKeyword())
        assertNotNull(usageDeclarationNode.allocateKeyword())
        assertEquals("atob", usageDeclarationNode.connectorPart().text)
    }
}