package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AttributeUsage
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class AttributeTest {
    @Test
    fun attributeUsageTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Attribute/attributeUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)
        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertEquals(1, namespace!!.ownedRelationship.size)
        val attributeUsage = namespace.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(attributeUsage is AttributeUsage)
        attributeUsage as AttributeUsage
        assertEquals("a", attributeUsage.declaredName)
    }
    fun attributeDefTest(){
        val  resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Attribute/attributeDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)
        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertEquals(1,namespace!!.ownedRelationship.size)
        val attributeDef = namespace.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(attributeDef is AttributeDefinition)
        attributeDef as AttributeDefinition
        assertEquals("a",attributeDef.declaredName)
    }
}