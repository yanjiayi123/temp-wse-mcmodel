package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class DefinitionAndUsageTest {
    @Test
    fun definitionTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/DefinitionAndUsage/definition.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertEquals(1, namespace!!.ownedRelationship.size)
        val partDefinitionA = namespace.ownedRelationship[0].ownedRelatedElement[0]
        assertEquals("a", partDefinitionA.declaredName)
        val partDefinitionB = partDefinitionA.ownedRelationship[0].ownedRelatedElement[0]
        assertEquals("b", partDefinitionB.declaredName)
        assertSame(partDefinitionA.ownedElement[0], partDefinitionB)
        assertSame(partDefinitionA.owner, namespace)
        assertSame(partDefinitionA.owningRelationship, namespace.ownedRelationship[0])
        assertSame(partDefinitionA.owningMembership, namespace.ownedRelationship[0])
        // assertSame(partDefinitionA.owningNamespace, namespace) // 未实现
    }

    @Test
    fun usageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/DefinitionAndUsage/usage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(partUsage is PartUsage)
        assertEquals("a", partUsage.declaredName)
    }

    @Test
    fun structureUsageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/DefinitionAndUsage/structureUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertEquals(5, namespace!!.ownedRelationship.size)
    }
}