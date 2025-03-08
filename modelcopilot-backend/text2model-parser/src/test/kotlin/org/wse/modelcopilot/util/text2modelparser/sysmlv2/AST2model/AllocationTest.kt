package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AllocationUsage
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class AllocationTest {
    @Test
    fun allocationDefTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Allocation/allocationDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val allocationDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as AllocationDefinition
        val allocationUsage = namespace.ownedRelationship[1].ownedRelatedElement[0] as AllocationUsage
        assertEquals("allocationTest", allocationDefinition.declaredName)
        assertEquals("test", allocationUsage.declaredName)
    }
}