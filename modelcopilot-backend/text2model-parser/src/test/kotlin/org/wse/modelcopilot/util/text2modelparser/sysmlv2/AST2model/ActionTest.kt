package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionDefinition
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartDefinition
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ActionTest {
    @Test
    fun actionDefTest(){
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Action/actionDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val actionDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(actionDefinition is ActionDefinition)
        actionDefinition as ActionDefinition
        assertEquals("TakePicture", actionDefinition.declaredName)
    }

    @Test
    fun structuredControlTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Action/structuredControl.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val actionDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(actionDefinition is ActionDefinition)
        actionDefinition as ActionDefinition
        assertEquals("structuredControl", actionDefinition.declaredName)
    }

    @Test
    fun performActionUsageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Action/performActionUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as PartDefinition
        assertEquals("Vehicle", partDefinition.declaredName)
    }

    @Test
    fun controlNodesTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Action/controlNodes.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        assertEquals(1, namespace!!.ownedRelationship.size)
        val actionDefinition = namespace.ownedRelationship[0].ownedRelatedElement[0]
        assertTrue(actionDefinition is ActionDefinition)
        actionDefinition as ActionDefinition
        assertEquals("ControlNodeTest", actionDefinition.declaredName)
    }
}