package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Redefinition
import org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ConnectionTest {
    @Test
    fun bindingTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/binding.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val bindingConnectorAsUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as BindingConnectorAsUsage
        assertEquals("bindingTest", bindingConnectorAsUsage.declaredName)
    }

    @Test
    fun successionTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/succession.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val successionAsUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as SuccessionAsUsage
        assertEquals("successionTest", successionAsUsage.declaredName)
    }

    @Test
    fun connectionDefTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/connectionDef.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val connectionDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as ConnectionDefinition
        assertEquals("myConnection", connectionDefinition.declaredName)
    }

    @Test
    fun connectionUsageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/connectionUsage.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val connectionUsage = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as ConnectionUsage
        assertEquals("testConnection", connectionUsage.declaredName)
    }

    @Test
    fun messageTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/message.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val message = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as FlowConnectionUsage
        assertEquals("testMessage", message.declaredName)
    }

    @Test
    fun streamingFlowTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/streamingFlow.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val partDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as PartDefinition
        assertEquals("Vehicle", partDefinition.declaredName)
        val flowConnectionUsage = partDefinition.ownedRelationship[2].ownedRelatedElement[0] as FlowConnectionUsage
        assertEquals("fuelFlow", flowConnectionUsage.declaredName)
    }

    @Test
    fun successionFlowTest() {
        val resource = javaClass.classLoader.getResource("SysMLv2/AST2model/Connection/successionFlow.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = ModelCodeParser()
        val namespace = parser.parseSysml(text)
        val actionDefinition = namespace!!.ownedRelationship[0].ownedRelatedElement[0] as ActionDefinition
        assertEquals("TakePicture", actionDefinition.declaredName)
        val successionFlowConnectionUsage = actionDefinition.ownedRelationship[2].ownedRelatedElement[0] as SuccessionFlowConnectionUsage
        val referenceSubsetting = successionFlowConnectionUsage.ownedRelationship[0].ownedRelatedElement[0].ownedRelationship[0] as ReferenceSubsetting
        val redefinition = successionFlowConnectionUsage.ownedRelationship[0].ownedRelatedElement[0].ownedRelationship[1].ownedRelatedElement[0].ownedRelationship[0] as Redefinition
        assertEquals("focus", referenceSubsetting.referencedFeature.declaredName)
        assertEquals("image", redefinition.redefinedFeature.declaredName)
    }
}