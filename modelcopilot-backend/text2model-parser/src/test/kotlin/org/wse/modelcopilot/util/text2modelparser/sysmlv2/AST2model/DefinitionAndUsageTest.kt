package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class DefinitionAndUsageTest {
    @Test
    fun definitionTest() {
        val resource = javaClass.classLoader.getResource("AST2model/DefinitionAndUsage/definition.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        assertEquals(1, namespace!!.ownedRelationship.size)
        val partDefinition = namespace.ownedRelationship[0].relatedElement[0]
        assertEquals("a", partDefinition.declaredName)
        assertEquals("b", partDefinition.ownedRelationship[0].ownedRelatedElement[0].declaredName)
    }

    @Test
    fun usageTest() {
        val resource = javaClass.classLoader.getResource("AST2model/DefinitionAndUsage/usage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        val partUsage = namespace!!.ownedRelationship[0].relatedElement[0]
        assertTrue(partUsage is PartUsage)
        assertEquals("a", partUsage.declaredName)
    }

    @Test
    fun structureUsageTest() {
        val resource = javaClass.classLoader.getResource("AST2model/DefinitionAndUsage/structureUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val namespace = parser.parse(text)
        assertEquals(3, namespace!!.ownedRelationship.size)
    }
}